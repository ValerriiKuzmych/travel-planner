-- Bring existing emails to canonical form (trimmed, lower-case)
UPDATE users
SET email = LOWER(TRIM(email))
WHERE email <> LOWER(TRIM(email));

-- Case-insensitive uniqueness, enforced by the database itself
CREATE UNIQUE INDEX ux_users_email_lower ON users (LOWER(email));