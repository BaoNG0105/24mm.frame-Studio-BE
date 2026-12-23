BEGIN;

DO $migration$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'public'
          AND table_name = 'users'
          AND column_name = 'id'
          AND data_type = 'bigint'
    ) THEN
        ALTER TABLE public.users ALTER COLUMN id DROP IDENTITY IF EXISTS;
        ALTER TABLE public.users ALTER COLUMN id TYPE uuid USING gen_random_uuid();
    END IF;
END;
$migration$;

COMMIT;
