CREATE DATABASE IF NOT EXISTS users_db CHARACTER SET utf8mb4;
GRANT ALL ON users_db.* TO 'noteapp'@'%';
CREATE DATABASE IF NOT EXISTS notes_db CHARACTER SET utf8mb4;
GRANT ALL ON notes_db.* TO 'noteapp'@'%';
CREATE DATABASE IF NOT EXISTS comments_db CHARACTER SET utf8mb4;
GRANT ALL ON comments_db.* TO 'noteapp'@'%';
