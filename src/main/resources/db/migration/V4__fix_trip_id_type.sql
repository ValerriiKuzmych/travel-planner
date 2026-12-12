
-- Remove the FK under any name it may have (Flyway or Hibernate generated)
ALTER TABLE activities DROP CONSTRAINT IF EXISTS fkkx78ofjocchsrmnsf02creh65;
ALTER TABLE activities DROP CONSTRAINT IF EXISTS fk_trip;

-- trip_id was created as BIGSERIAL by mistake: remove auto-increment, make plain BIGINT
ALTER TABLE activities ALTER COLUMN trip_id DROP DEFAULT;
ALTER TABLE activities ALTER COLUMN trip_id TYPE BIGINT;
DROP SEQUENCE IF EXISTS activities_trip_id_seq;

-- Recreate the FK
ALTER TABLE activities
    ADD CONSTRAINT fk_trip FOREIGN KEY (trip_id) REFERENCES trips(id);