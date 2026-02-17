-- =============================================================
-- Run this ONCE as a PostgreSQL superuser (postgres):
--   psql -U postgres -f setup-database.sql
-- =============================================================

-- 1. Create user if not exists
DO $$
BEGIN
  IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'audio') THEN
    CREATE ROLE audio LOGIN PASSWORD 'audio';
  END IF;
END $$;

-- 2. Create database if not exists
SELECT 'CREATE DATABASE audiobooksdb OWNER audio'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'audiobooksdb')\gexec

-- 3. Connect to the database and grant permissions
\c audiobooksdb

GRANT ALL ON SCHEMA public TO audio;
GRANT CREATE ON SCHEMA public TO audio;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO audio;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO audio;

-- 4. Create table
CREATE TABLE IF NOT EXISTS audiobook (
    id           BIGSERIAL PRIMARY KEY,
    title        VARCHAR(255)     NOT NULL,
    author       VARCHAR(255)     NOT NULL,
    genre        VARCHAR(100)     NOT NULL,
    duration_min INT              NOT NULL,
    read_order   DOUBLE PRECISION NOT NULL DEFAULT 0,
    pinned       BOOLEAN          NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMP        NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_audiobook_read_order ON audiobook(read_order);
CREATE INDEX IF NOT EXISTS idx_audiobook_pinned     ON audiobook(pinned);

-- Grant table-level access to audio user
GRANT ALL ON TABLE audiobook TO audio;
GRANT USAGE, SELECT ON SEQUENCE audiobook_id_seq TO audio;

-- 5. Seed 100 rows (skipped if already seeded)
INSERT INTO audiobook (title, author, genre, duration_min, read_order, pinned)
SELECT * FROM (VALUES
  ('The Hitchhiker''s Guide to the Galaxy', 'Douglas Adams', 'Sci-Fi', 215, 1, false),
  ('Dune', 'Frank Herbert', 'Sci-Fi', 1260, 2, false),
  ('Ender''s Game', 'Orson Scott Card', 'Sci-Fi', 624, 3, false),
  ('Foundation', 'Isaac Asimov', 'Sci-Fi', 480, 4, false),
  ('Neuromancer', 'William Gibson', 'Sci-Fi', 540, 5, false),
  ('The Martian', 'Andy Weir', 'Sci-Fi', 492, 6, false),
  ('1984', 'George Orwell', 'Dystopia', 600, 7, false),
  ('Brave New World', 'Aldous Huxley', 'Dystopia', 558, 8, false),
  ('Fahrenheit 451', 'Ray Bradbury', 'Dystopia', 336, 9, false),
  ('The Hunger Games', 'Suzanne Collins', 'Dystopia', 660, 10, false),
  ('To Kill a Mockingbird', 'Harper Lee', 'Classic', 756, 11, false),
  ('Pride and Prejudice', 'Jane Austen', 'Classic', 690, 12, false),
  ('The Great Gatsby', 'F. Scott Fitzgerald', 'Classic', 270, 13, false),
  ('Moby Dick', 'Herman Melville', 'Classic', 1320, 14, false),
  ('Crime and Punishment', 'Fyodor Dostoevsky', 'Classic', 1380, 15, false),
  ('The Hobbit', 'J.R.R. Tolkien', 'Fantasy', 672, 16, false),
  ('The Fellowship of the Ring', 'J.R.R. Tolkien', 'Fantasy', 1116, 17, false),
  ('The Two Towers', 'J.R.R. Tolkien', 'Fantasy', 1080, 18, false),
  ('The Return of the King', 'J.R.R. Tolkien', 'Fantasy', 1080, 19, false),
  ('Harry Potter and the Sorcerer''s Stone', 'J.K. Rowling', 'Fantasy', 498, 20, false),
  ('Harry Potter and the Chamber of Secrets', 'J.K. Rowling', 'Fantasy', 516, 21, false),
  ('Harry Potter and the Prisoner of Azkaban', 'J.K. Rowling', 'Fantasy', 636, 22, false),
  ('Harry Potter and the Goblet of Fire', 'J.K. Rowling', 'Fantasy', 1128, 23, false),
  ('A Game of Thrones', 'George R.R. Martin', 'Fantasy', 1716, 24, false),
  ('A Clash of Kings', 'George R.R. Martin', 'Fantasy', 1776, 25, false),
  ('The Name of the Wind', 'Patrick Rothfuss', 'Fantasy', 1008, 26, false),
  ('American Gods', 'Neil Gaiman', 'Fantasy', 780, 27, false),
  ('Good Omens', 'Terry Pratchett', 'Fantasy', 528, 28, false),
  ('The Blade Itself', 'Joe Abercrombie', 'Fantasy', 720, 29, false),
  ('Mistborn', 'Brandon Sanderson', 'Fantasy', 936, 30, false),
  ('The Way of Kings', 'Brandon Sanderson', 'Fantasy', 2352, 31, false),
  ('Sapiens', 'Yuval Noah Harari', 'Non-Fiction', 900, 32, false),
  ('Homo Deus', 'Yuval Noah Harari', 'Non-Fiction', 840, 33, false),
  ('Thinking, Fast and Slow', 'Daniel Kahneman', 'Non-Fiction', 1140, 34, false),
  ('The Power of Now', 'Eckhart Tolle', 'Non-Fiction', 456, 35, false),
  ('Atomic Habits', 'James Clear', 'Non-Fiction', 330, 36, false),
  ('Outliers', 'Malcolm Gladwell', 'Non-Fiction', 420, 37, false),
  ('The Tipping Point', 'Malcolm Gladwell', 'Non-Fiction', 390, 38, false),
  ('Freakonomics', 'Steven Levitt', 'Non-Fiction', 396, 39, false),
  ('Born a Crime', 'Trevor Noah', 'Memoir', 426, 40, false),
  ('Educated', 'Tara Westover', 'Memoir', 690, 41, false),
  ('Becoming', 'Michelle Obama', 'Memoir', 1140, 42, false),
  ('The Glass Castle', 'Jeannette Walls', 'Memoir', 540, 43, false),
  ('I Know Why the Caged Bird Sings', 'Maya Angelou', 'Memoir', 660, 44, false),
  ('Gone Girl', 'Gillian Flynn', 'Thriller', 576, 45, false),
  ('The Girl with the Dragon Tattoo', 'Stieg Larsson', 'Thriller', 1104, 46, false),
  ('The Da Vinci Code', 'Dan Brown', 'Thriller', 720, 47, false),
  ('Inferno', 'Dan Brown', 'Thriller', 690, 48, false),
  ('Big Little Lies', 'Liane Moriarty', 'Thriller', 630, 49, false),
  ('The Silent Patient', 'Alex Michaelides', 'Thriller', 504, 50, false),
  ('In the Woods', 'Tana French', 'Thriller', 720, 51, false),
  ('Sharp Objects', 'Gillian Flynn', 'Thriller', 396, 52, false),
  ('And Then There Were None', 'Agatha Christie', 'Mystery', 330, 53, false),
  ('Murder on the Orient Express', 'Agatha Christie', 'Mystery', 348, 54, false),
  ('The Hound of the Baskervilles', 'Arthur Conan Doyle', 'Mystery', 372, 55, false),
  ('The Big Sleep', 'Raymond Chandler', 'Mystery', 318, 56, false),
  ('In Cold Blood', 'Truman Capote', 'Crime', 756, 57, false),
  ('Silence of the Lambs', 'Thomas Harris', 'Crime', 540, 58, false),
  ('No Country for Old Men', 'Cormac McCarthy', 'Crime', 360, 59, false),
  ('The Road', 'Cormac McCarthy', 'Post-Apocalyptic', 372, 60, false),
  ('Station Eleven', 'Emily St. John Mandel', 'Post-Apocalyptic', 480, 61, false),
  ('World War Z', 'Max Brooks', 'Post-Apocalyptic', 540, 62, false),
  ('Ready Player One', 'Ernest Cline', 'Sci-Fi', 684, 63, false),
  ('Snow Crash', 'Neal Stephenson', 'Sci-Fi', 900, 64, false),
  ('The Left Hand of Darkness', 'Ursula K. Le Guin', 'Sci-Fi', 576, 65, false),
  ('Flowers for Algernon', 'Daniel Keyes', 'Sci-Fi', 480, 66, false),
  ('The Giver', 'Lois Lowry', 'Dystopia', 264, 67, false),
  ('Divergent', 'Veronica Roth', 'Dystopia', 600, 68, false),
  ('The Maze Runner', 'James Dashner', 'Dystopia', 570, 69, false),
  ('A Wrinkle in Time', 'Madeleine L''Engle', 'Fantasy', 288, 70, false),
  ('The Chronicles of Narnia', 'C.S. Lewis', 'Fantasy', 840, 71, false),
  ('Eragon', 'Christopher Paolini', 'Fantasy', 852, 72, false),
  ('The Alchemist', 'Paulo Coelho', 'Fiction', 312, 73, false),
  ('One Hundred Years of Solitude', 'Gabriel García Márquez', 'Fiction', 900, 74, false),
  ('The Kite Runner', 'Khaled Hosseini', 'Fiction', 558, 75, false),
  ('A Thousand Splendid Suns', 'Khaled Hosseini', 'Fiction', 600, 76, false),
  ('Life of Pi', 'Yann Martel', 'Fiction', 534, 77, false),
  ('The Book Thief', 'Markus Zusak', 'Fiction', 762, 78, false),
  ('All the Light We Cannot See', 'Anthony Doerr', 'Fiction', 906, 79, false),
  ('The Nightingale', 'Kristin Hannah', 'Fiction', 756, 80, false),
  ('Where the Crawdads Sing', 'Delia Owens', 'Fiction', 600, 81, false),
  ('Circe', 'Madeline Miller', 'Mythology', 600, 82, false),
  ('The Song of Achilles', 'Madeline Miller', 'Mythology', 480, 83, false),
  ('Percy Jackson and the Lightning Thief', 'Rick Riordan', 'Mythology', 558, 84, false),
  ('Norse Mythology', 'Neil Gaiman', 'Mythology', 360, 85, false),
  ('Guns, Germs, and Steel', 'Jared Diamond', 'Non-Fiction', 930, 86, false),
  ('The Selfish Gene', 'Richard Dawkins', 'Non-Fiction', 780, 87, false),
  ('A Brief History of Time', 'Stephen Hawking', 'Non-Fiction', 330, 88, false),
  ('The Art of War', 'Sun Tzu', 'Non-Fiction', 126, 89, false),
  ('Meditations', 'Marcus Aurelius', 'Philosophy', 240, 90, false),
  ('Man''s Search for Meaning', 'Viktor Frankl', 'Philosophy', 294, 91, false),
  ('The Republic', 'Plato', 'Philosophy', 900, 92, false),
  ('Walden', 'Henry David Thoreau', 'Philosophy', 540, 93, false),
  ('The Subtle Art of Not Giving a F*ck', 'Mark Manson', 'Self-Help', 330, 94, false),
  ('Can''t Hurt Me', 'David Goggins', 'Self-Help', 540, 95, false),
  ('The 48 Laws of Power', 'Robert Greene', 'Self-Help', 1080, 96, false),
  ('How to Win Friends and Influence People', 'Dale Carnegie', 'Self-Help', 450, 97, false),
  ('Rich Dad Poor Dad', 'Robert Kiyosaki', 'Finance', 330, 98, false),
  ('The Intelligent Investor', 'Benjamin Graham', 'Finance', 900, 99, false),
  ('Zero to One', 'Peter Thiel', 'Business', 336, 100, false)
) AS v(title, author, genre, duration_min, read_order, pinned)
WHERE NOT EXISTS (SELECT 1 FROM audiobook LIMIT 1);

-- Confirm
SELECT COUNT(*) AS total_rows FROM audiobook;
