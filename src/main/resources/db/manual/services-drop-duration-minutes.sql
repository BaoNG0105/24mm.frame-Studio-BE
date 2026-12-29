BEGIN;

ALTER TABLE public.services
    DROP COLUMN IF EXISTS duration_minutes;

COMMIT;
