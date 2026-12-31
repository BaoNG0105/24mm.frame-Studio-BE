BEGIN;

INSERT INTO public.staff_profiles (user_id)
SELECT id
FROM public.users
WHERE role = 'STAFF'
ON CONFLICT (user_id) DO NOTHING;

COMMIT;
