BEGIN;

ALTER TABLE public.services
    ALTER COLUMN price_vnd DROP NOT NULL;

COMMIT;
