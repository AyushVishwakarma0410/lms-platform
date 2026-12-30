package com.lms.lms_backend.controller;

import com.lms.lms_backend.model.Submission;
import com.lms.lms_backend.model.Task;
import com.lms.lms_backend.repository.*;
import com.lms.lms_backend.security.Access;
import com.lms.lms_backend.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/work")
public class WorkController {
    @Autowired private TaskRepository tasks;
    @Autowired private SubmissionRepository submissions;
    @Autowired private MaterialRepository enrolled;
    @Autowired private UserRepository users;
    @Autowired private Access access;
    @Autowired private Completion completion;
    @Autowired private ProgressService progress;
    @Autowired private Modules modules;
    @Autowired private AiGrader ai;

    record Answer(List<String> choices, String text) {}
    record Grade(Integer marks, String feedback) {}
    record Board(List<Task> tasks, List<Submission> submissions, boolean certificate, List<Locked> locked) {}
    record Locked(int module, String title, String reason) {}

    @GetMapping("/course/{courseId}")
    public ResponseEntity<Board> board(@PathVariable Long courseId, Authentication auth) {
        boolean manage = access.course(courseId);
        if (!manage && !enrolled.isEnrolled(courseId, auth.getName())) return ResponseEntity.status(403).build();
        List<Task> list = tasks.findByCourseIdOrderById(courseId);
        List<Submission> subs = submissions.findByCourseId(courseId);
        subs.forEach(s -> s.setGraded(s.getScore() != null && !Boolean.TRUE.equals(s.getPending())));
        if (manage) return ResponseEntity.ok(new Board(list, subs, false, List.of()));

        // Work out locks and completion BEFORE hiding any scores below
        int open = modules.openUpTo(courseId, auth.getName());
        boolean done = completion.percentage(courseId, auth.getName()) != null;
        var blocked = list.stream().filter(t -> Modules.number(t.getModule()) <= open
                && modules.waitingForPrevious(t, auth.getName())).map(Task::getId).toList();
        var visible = list.stream().filter(t -> Modules.number(t.getModule()) <= open && !blocked.contains(t.getId())).toList();
        var mine = subs.stream().filter(s -> s.getEmail().equals(auth.getName())).toList();
        var assignments = list.stream().filter(t -> t.getKind().equals("ASSIGNMENT")).map(Task::getId).toList();
        mine.forEach(s -> { if (assignments.contains(s.getTaskId())) s.setScore(null); });
        visible.forEach(t -> t.getQuestions().forEach(q -> {
            q.setCorrect(null);
            q.setFillAnswer(null);
            q.setModelAnswer(null);
        }));
        return ResponseEntity.ok(new Board(visible, mine, done, list.stream()
                .filter(t -> !visible.contains(t))
                .map(t -> new Locked(Modules.number(t.getModule()), t.getTitle(), blocked.contains(t.getId())
                        ? "Pass the previous assignment first" : "Pass the earlier modules first")).toList()));
    }

    @PostMapping("/course/{courseId}")
    public ResponseEntity<?> create(@PathVariable Long courseId, @RequestBody Task task) {
        if (!access.course(courseId)) return ResponseEntity.status(403).build();
        boolean quiz = "QUIZ".equals(task.getKind());
        if (task.getTitle() == null || task.getTitle().isBlank() || (!quiz && !"ASSIGNMENT".equals(task.getKind()))
                || (quiz && task.getQuestions().isEmpty())) {
            return ResponseEntity.badRequest().body("Add a title, and for a quiz at least one question");
        }
        if (quiz) task.setMaxMarks(task.getQuestions().stream().mapToInt(Task.Question::worth).sum());
        if (task.getPassMarks() != null && (task.getPassMarks() < 0 || task.getPassMarks() > task.total())) {
            return ResponseEntity.badRequest().body("Passing marks must be from 0 to " + task.total());
        }
        task.setId(null);
        task.setCourseId(courseId);
        var saved = tasks.save(task);
        progress.syncCourse(courseId);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Task changes) {
        Task task = tasks.findById(id).orElse(null);
        if (task == null) return ResponseEntity.notFound().build();
        if (!access.course(task.getCourseId())) return ResponseEntity.status(403).build();
        if (changes.getTitle() == null || changes.getTitle().isBlank()) {
            return ResponseEntity.badRequest().body("Add a title");
        }
        // Questions and marks are frozen once anyone has answered
        boolean answered = submissions.findByCourseId(task.getCourseId()).stream().anyMatch(s -> s.getTaskId().equals(id));
        task.setTitle(changes.getTitle());
        task.setInstructions(changes.getInstructions());
        task.setModule(changes.getModule());
        task.setDueDate(changes.getDueDate());
        task.setMandatory(changes.getMandatory());
        task.setRequiresPrevious(changes.getRequiresPrevious());
        task.setRetake(changes.getRetake());
        task.setMaxAttempts(changes.getMaxAttempts());
        if (!answered) {
            if (task.getKind().equals("QUIZ")) {
                if (changes.getQuestions().isEmpty()) return ResponseEntity.badRequest().body("Add a question");
                task.setQuestions(changes.getQuestions());
                task.setMaxMarks(changes.getQuestions().stream().mapToInt(Task.Question::worth).sum());
            } else {
                task.setMaxMarks(changes.getMaxMarks());
            }
            task.setPassMarks(changes.getPassMarks());
        }
        tasks.save(task);
        progress.syncCourse(task.getCourseId());
        return ResponseEntity.ok(answered ? "Saved. Questions and marks are locked because students have answered." : "Saved");
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> delete(@PathVariable Long id) {
        Task task = tasks.findById(id).orElse(null);
        if (task == null) return ResponseEntity.notFound().build();
        if (!access.course(task.getCourseId())) return ResponseEntity.status(403).build();
        if (task.getKind().equals("ASSIGNMENT") && tasks.findByCourseIdOrderById(task.getCourseId()).stream()
                .filter(t -> t.getKind().equals("ASSIGNMENT")).count() == 1) {
            return ResponseEntity.badRequest().body("A course needs at least one assignment");
        }
        submissions.deleteByTaskId(id);
        tasks.delete(task);
        progress.syncCourse(task.getCourseId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<?> submit(@PathVariable Long id, @RequestBody Answer body, Authentication auth) {
        Task task = tasks.findById(id).orElse(null);
        if (task == null) return ResponseEntity.notFound().build();
        String email = auth.getName();
        if (!enrolled.isEnrolled(task.getCourseId(), email)) return ResponseEntity.status(403).build();
        if (Modules.number(task.getModule()) > modules.openUpTo(task.getCourseId(), email)) {
            return ResponseEntity.badRequest().body("Finish the earlier modules first");
        }
        if (modules.waitingForPrevious(task, email)) {
            return ResponseEntity.badRequest().body("Pass the previous assignment first");
        }
        if (task.getDueDate() != null && LocalDate.now().isAfter(task.getDueDate())) {
            return ResponseEntity.badRequest().body("The deadline has passed");
        }
        Submission s = submissions.findByTaskIdAndEmail(id, email).orElseGet(Submission::new);
        s.setTaskId(id);
        s.setCourseId(task.getCourseId());
        s.setEmail(email);
        s.setName(users.findByEmail(email).orElseThrow().getName());
        int used = s.getAttempts() == null ? 0 : s.getAttempts();

        if (task.getKind().equals("ASSIGNMENT")) {
            if (s.getScore() != null) return ResponseEntity.badRequest().body("This assignment is already graded");
            if (body.text() == null || body.text().isBlank()) return ResponseEntity.badRequest().body("Write your answer first");
            s.setAnswer(body.text());
        } else {
            var qs = task.getQuestions();
            if (body.choices() == null || body.choices().size() != qs.size()) {
                return ResponseEntity.badRequest().body("Answer every question");
            }
            if ("REQUEST".equals(task.getRetake()) && used > 0 && !"ALLOWED".equals(s.getRetake())) {
                return ResponseEntity.badRequest().body("Ask your tutor for a retest first");
            }
            boolean limited = task.getRetake() == null || task.getRetake().equals("LIMITED");
            if (limited && task.getMaxAttempts() != null && used >= task.getMaxAttempts()) {
                return ResponseEntity.badRequest().body("No attempts left");
            }
            if (task.getRetake() == null && s.getScore() != null && qs.stream().anyMatch(q -> "WRITTEN".equals(q.getType()))) {
                return ResponseEntity.badRequest().body("This quiz is already graded");
            }
            int got = 0, max = 0;
            boolean waiting = false;
            StringBuilder sheet = new StringBuilder();
            for (int i = 0; i < qs.size(); i++) {
                var q = qs.get(i);
                String given = body.choices().get(i) == null ? "" : body.choices().get(i).trim();
                boolean written = "WRITTEN".equals(q.getType());
                Integer marks;
                if (written) {
                    marks = "AI".equals(q.getGrader())
                            ? ai.mark(q.getPrompt(), q.getModelAnswer(), given, q.worth()) : null;
                } else {
                    String right = q.getType() == null || q.getType().equals("CHOICE")
                            ? String.valueOf(q.getCorrect()) : q.getFillAnswer();
                    marks = right != null && given.equalsIgnoreCase(right.trim()) ? q.worth() : 0;
                }
                max += q.worth();
                if (marks == null) waiting = true; else got += marks;
                if (written) {
                    sheet.append(i + 1).append(". ").append(q.getPrompt()).append("\nAnswer: ").append(given)
                            .append(marks == null ? "\n(needs marking)" : "\nAI marks: " + marks + "/" + q.worth()).append("\n\n");
                }
            }
            if (waiting) sheet.append("Other questions and AI marks so far: ").append(got).append("/").append(max);
            s.setAnswer(sheet.substring(0, Math.min(sheet.length(), 4000)));
            int score = Math.round(got * 100f / max);
            s.setPending(waiting); // an earlier score is kept while waiting
            if (!waiting && (s.getScore() == null || score > s.getScore())) s.setScore(score); // best attempt counts
        }
        s.setAttempts(used + 1);
        s.setRetake(null); // an allowed retest is used up
        Submission saved;
        try {
            saved = submissions.save(s);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            return ResponseEntity.status(409).body("Already submitted. Refresh the page.");
        }
        progress.sync(s.getCourseId(), email);
        return ResponseEntity.ok(saved.getId());
    }

    @PostMapping("/submissions/{id}/request-retake")
    public ResponseEntity<?> requestRetake(@PathVariable Long id, Authentication auth) {
        Submission s = submissions.findById(id).orElse(null);
        if (s == null || !s.getEmail().equals(auth.getName())) return ResponseEntity.status(403).build();
        s.setRetake("REQUESTED");
        submissions.save(s);
        return ResponseEntity.ok(id);
    }

    @PostMapping("/submissions/{id}/retake")
    public ResponseEntity<?> decideRetake(@PathVariable Long id, @RequestParam boolean allow) {
        Submission s = submissions.findById(id).orElse(null);
        if (s == null) return ResponseEntity.notFound().build();
        if (!access.course(s.getCourseId())) return ResponseEntity.status(403).build();
        if (!"REQUESTED".equals(s.getRetake())) return ResponseEntity.badRequest().body("No retest was requested");
        s.setRetake(allow ? "ALLOWED" : "DENIED");
        submissions.save(s);
        return ResponseEntity.ok(id);
    }

    @PatchMapping("/submissions/{id}")
    public ResponseEntity<?> grade(@PathVariable Long id, @RequestBody Grade grade) {
        Submission s = submissions.findById(id).orElse(null);
        if (s == null) return ResponseEntity.notFound().build();
        if (!access.course(s.getCourseId())) return ResponseEntity.status(403).build();
        int max = tasks.findById(s.getTaskId()).orElseThrow().total();
        if (grade.marks() == null || grade.marks() < 0 || grade.marks() > max) {
            return ResponseEntity.badRequest().body("Marks must be from 0 to " + max);
        }
        int percent = Math.round(grade.marks() * 100f / max);
        boolean retest = Boolean.TRUE.equals(s.getPending()) && s.getScore() != null;
        s.setScore(retest ? Math.max(percent, s.getScore()) : percent); // best attempt counts
        s.setPending(false);
        s.setFeedback(grade.feedback());
        submissions.save(s);
        progress.sync(s.getCourseId(), s.getEmail());
        return ResponseEntity.ok(id);
    }
}
