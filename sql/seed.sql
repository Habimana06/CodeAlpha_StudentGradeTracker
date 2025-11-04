USE student_grade_tracker;

INSERT INTO students (name, email) VALUES
  ('Alice Johnson', 'alice@example.com'),
  ('Bob Smith', 'bob@example.com'),
  ('Charlie Lee', 'charlie@example.com');

INSERT INTO grades (student_id, subject, score) VALUES
  (1, 'Math', 88.5),
  (1, 'Science', 92.0),
  (1, 'History', 75.0),
  (2, 'Math', 69.0),
  (2, 'Science', 81.0),
  (3, 'Math', 95.0),
  (3, 'Science', 89.0),
  (3, 'English', 93.5);


