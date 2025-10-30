-- !!!!NOT UPDATED
--
-- Select the 20 first comics that have the higher score and with different ISBN
--
SELECT DISTINCT ON (c.ISBN) c.ID, c.title, c.photo, u.username, u.province, u.city, u.username
FROM comXchange.comic c JOIN comXchange.appUser u ON c.appUser = u.ID
ORDER BY c.score DESC
LIMIT 20;

--
-- Get the comic's info only if the owner has made it visible to the other users of the web app
--
SELECT *
FROM comXchange.comic c
WHERE c.visible = TRUE;

--
-- Compute the reputation of a user (based on the review he reached as a borrower or lender).
-- Take the user's information that must be shown to the other users.
--
WITH reputations AS (
    SELECT rb.user_id, reputation_as_borrower, reputation_as_lender
    FROM
        (SELECT n.borrower AS user_id, AVG(n.borrower_review) AS reputation_as_borrower
         FROM comXchange.negotiation n
         WHERE n.borrower_review IS NOT NULL
         GROUP BY n.borrower) AS rb
        JOIN
        (SELECT n.lender AS user_id, AVG(n.lender_review) AS reputation_as_lender
         FROM comXchange.negotiation n
         WHERE n.lender_review IS NOT NULL
         GROUP BY n.borrower) AS rl
        ON rb.user_id = rl.user_id
)
SELECT u.username, u.name, u.surname, u.email, u.province, u.city, c.title, c.photo, r.reputation_as_borrower, r.reputation_as_lender
FROM (comXchange.appUser u LEFT JOIN reputations r ON u.ID = r.user_id) AS user_with_reputation
    LEFT JOIN comXchange.comic c
        ON result_1.ID = c.appUser
WHERE u.ID = ?;




--
-- update the score of the comic if exchange has been completed
--
UPDATE comXchange.comic c
SET c.score = (
    SELECT AVG(comic_review)
    FROM comXchange.negotiation n
    WHERE n.exchange_completed = TRUE AND n.comic = c.ID AND n.comic_review IS NOT NULL
)
WHERE c.ID = 12
  AND EXISTS (
    SELECT 1
    FROM comXchange.negotiation AS n
    WHERE n.comic = c.ID AND n.comic_review IS NOT NULL AND n.exchange_completed = TRUE
);

--
-- Show the requests received by a user, related to a specific comic
-- comic depends on which button has been pressed by the user, the user depends on who is performing the operation
--
SELECT borrower.username, n.ID, n.sending_time, n.approval_status, n.comic_delivery, n.delivery_ack, n.exchange_completed
FROM comXchange.appUser borrower JOIN comXchange.negotiation n ON n.borrower = borrower.ID
WHERE n.lender = ? AND n.comic = ? AND n.approval_status != FALSE;

--
-- Show the final status of the exchanges AS LENDER (requests accepted) related to a specific comic: in particular, they
-- can be completed or failed (if delivery = FALSE or ack_delivery = FALSE or exchange_completed =FALSE)
-- comic depends on which button has been pressed by the user, the user depends on who is performing the operation
--
SELECT borrower.username AS borrower_username, n.ID AS ID_negotiation, n.comic_delivery, n.delivery_ack, n.exchange_completed, n.lender_review
FROM comXchange.appUser borrower JOIN comXchange.negotiation n ON n.borrower = borrower.ID
WHERE n.lender = ? AND n.comic = ? AND n.approval_status == TRUE;

--
-- Show the final status of the exchanges AS BORROWER
--
SELECT lender.username AS lender_username, n.ID AS ID_negotiation, n.comic_delivery, n.delivery_ack, n.exchange_completed, n.borrower_review, n.comic_review
FROM comXchange.appUser lender JOIN comXchange.negotiation n ON n.lender = lender.ID
WHERE n.borrower = ? AND n.comic = ?;

--
--  Show the library of the user: all its comics (where he can set the label "visible or not")
--  It's necessary the title of the comic, the states on_loan and visible
--
SELECT c.ID, c.title, c.on_loan, c.visible
FROM comXchange.comic c
WHERE c.appUser = ?;

--
--  Get requests sent that have not received response yet -> we want to see the "Comic" in the same format
--  of the comics in the homepage (except for province and city)
--  It's necessary the title of the comic, the username of the lender and the first photo
--

SELECT lender.username AS lender_username, c.title, c.photo
FROM     comXchange.negotiation AS n
         JOIN comXchange.appUser AS lender ON n.lender = lender.ID
         JOIN comXchange.comic AS c ON n.comic = c.ID
WHERE n.borrower = ? AND n.approval_status == NULL;

--
-- Loan's management
--
SELECT n.ID, n.approval_status, n.comic_delivey, n.delivery_ack, n.exchange_completed, n.comic, n.lender, n.borrower
FROM comXchange.negotiation n
WHERE n.ID = 12; --OPZIONALE--

--
-- To make a loan's request acccepted ore refused by the lender
--
UPDATE comXchange.negotiation n
SET approval_status = ?
WHERE n.ID = ?;
--
-- To notify the delivery of the comic to the borrower
--
UPDATE comXchange.negotiation n
SET comic_delivery = ?
WHERE n.ID = ? AND n.approval_status = TRUE;
--
-- To confirm the delivery of the comic
--
UPDATE comXchange.negotiation n
SET delivery_ack = ?
WHERE n.ID = ? AND n.comic_delivery = TRUE;
--
-- To notify that the exchange has been successfully completed
--
UPDATE comXchange.negotiation n
SET exchange_completed = ?
WHERE n.ID = ? AND n.delivery_ack = TRUE;

--
-- To save a comic of another user
--
INSERT INTO comXchange.saved(appUser, comic)
SELECT c.ID, u.ID
FROM comXchange.comic c, comXchange.appUser u
WHERE u.ID = 10 AND c.ID = 12 AND c.appUser != u.ID;


--
-- Given a negotiation, have access to the chat between the lender=sender
--
SELECT m.*
FROM comXchange.negotiation n JOIN  comXchange.message m
    ON ((n.lender = m.sender AND n.borrower = m.receiver) OR (n.lender = m.receiver AND n.borrower = m.sender))
ORDER BY m.timestamp
;

--
-- To insert a new message written by the lender of the negotiation only if it's not completed and it's not failed
--
INSERT INTO comXchange.message(text, timestam, sender, receiver)
SELECT 'New mex from lender', CURRENT_TIMESTAMP, n.lender, n.borrower
FROM comXchange.negotiation n
WHERE n.borrower = 100 AND n.lender = 45  AND n.comic_delivery != FALSE AND n.delivery_ack != FALSE AND n.approval_status = TRUE AND n.exchange_completed = FALSE;
--
-- To insert a new message written by the borrower  of the negotiation only if it's not completed and it's not failed
--
INSERT INTO comXchange.message(text, timestam, sender, receiver)
SELECT 'New mex from borrower', CURRENT_TIMESTAMP, n.borrower, n.lender
FROM comXchange.negotiation n
WHERE n.borrower = 100 AND n.lender = 45  AND n.comic_delivery != FALSE AND n.delivery_ack != FALSE AND n.approval_status = TRUE AND n.exchange_completed = FALSE;

--
-- insert a new mex (so the 2 users can chat) only if there's been at least a negotiation between them (approval_status = true)
--
INSERT INTO comXchange.message (text, timestamp, sender, receiver)
SELECT 'New mex from lender', CURRENT_TIMESTAMP, n.lender, n.borrower
FROM comXchange.negotiation n
WHERE EXISTS (
    SELECT 1
    FROM comXchange.negotiation n2
    WHERE  n.borrower = 100 AND n.lender = 45   AND approval_status = TRUE
      AND ((n2.lender = n.lender AND n2.borrower = n.borrower) OR (n2.lender = n.borrower AND n2.borrower = n.lender))
);

INSERT INTO comXchange.message (text, timestamp, sender, receiver)
SELECT 'New mex from borrower', CURRENT_TIMESTAMP, n.borrower, n.lender
FROM comXchange.negotiation n
WHERE EXISTS (
    SELECT 1
    FROM comXchange.negotiation n2
    WHERE  n.borrower = 100 AND n.lender = 45 AND approval_status = TRUE
      AND ((n2.lender = n.lender AND n2.borrower = n.borrower) OR (n2.lender = n.borrower AND n2.borrower = n.lender))
);

--most rated
SELECT DISTINCT ON (c.ISBN) c.title, c.photo, u.province, u.city
FROM comXchange.comic c
    JOIN comXchange.appUser u ON c.appUser = u.ID
    JOIN comXchange.negotiation n ON c.ID = n.comic
WHERE n.exchange_completed = TRUE AND c.visible= TRUE
ORDER BY c.score DESC;

--Select by category
SELECT DISTINCT ON (c.ISBN) c.title, c.photo, u.province, u.city, u.username
FROM comXchange.comic c
    JOIN comXchange.appUser u ON c.appUser = u.ID
WHERE c.category = 'comic' AND c.visible = 1

    LIMIT 20;

--show saved
SELECT c.title, c.photo, u.province, u.city, u.username
FROM comXchange.saved s
         JOIN comXchange.comic c ON s.comic = c.ID
         JOIN comXchange.appUser u ON c.appUser = u.ID
WHERE s.appUser = [ID_dell_utente] AND c.visible = TRUE;

--search
SELECT c.title, c.photo, u.province, u.city, , u.username
FROM comXchange.comic c
         JOIN comXchange.appUser u ON c.appUser = u.ID
WHERE c.title LIKE '%searched-word%';

--search ordered by score
SELECT c.title, c.photo, u.province, u.city, , u.username
FROM comXchange.comic c
         JOIN comXchange.appUser u ON c.appUser = u.ID
WHERE c.title LIKE '%searched-word%'
ORDER BY c.score DESC;

--filter by
SELECT c.title, c.photo, u.province, u.city, , u.username
FROM comXchange.comic c
         JOIN comXchange.appUser u ON c.appUser = u.ID
WHERE c.title LIKE '%searched-word%'
  AND u.province = 'province'

--filter by on_loan
SELECT c.title, c.photo, u.province, u.city, u.username
FROM comXchange.comic c
         JOIN comXchange.appUser u ON c.appUser = u.ID
WHERE c.title LIKE '%searched-word%'
  AND c.on_loan = FALSE

--login
SELECT *
FROM comXchange.appUser
WHERE username = 'username123' AND psw = md5('password123');

--register
INSERT INTO comXchange.appUser (name, surname, username, psw, province, city, CAP, mail, phone, coins_counter, penalty_counter, photo)

-- remove coins to the lender
UPDATE comXchange.appUser
SET coins_counter = coins_counter - 3
WHERE ID = [ID_dell_utente];

--add  coins to the borrower
UPDATE comXchange.appUser
SET coins_counter = coins_counter + 5
WHERE ID = [ID_dell_utente];

--add review of the comic to the negotiation
UPDATE comXchange.negotiation
SET comic_review = [valore_review]
WHERE comic = [ID_comic];

--add review of the comic to the negotiation
UPDATE comXchange.negotiation
SET borrower_review = [valore_review]
WHERE comic = [ID_comic];




