BEGIN;

DO $migration$
BEGIN
    IF to_regclass('public.studio_services') IS NULL THEN
        IF to_regclass('public.studio_service_images') IS NOT NULL THEN
            RAISE EXCEPTION 'studio_service_images exists without studio_services';
        END IF;
        RETURN;
    END IF;

    IF to_regclass('public.services') IS NOT NULL THEN
        RAISE EXCEPTION 'Both studio_services and services exist. Reconcile them before migrating.';
    END IF;

    IF to_regclass('public.studio_service_images') IS NULL THEN
        RAISE EXCEPTION 'studio_service_images is missing. Verify the source schema before migrating.';
    END IF;

    LOCK TABLE public.studio_services, public.studio_service_images IN ACCESS EXCLUSIVE MODE;

    ALTER TABLE public.studio_services RENAME TO services;
    ALTER TABLE public.services ADD COLUMN image_urls varchar(2048)[];

    UPDATE public.services AS service
    SET image_urls = ARRAY(
        SELECT image.image_url
        FROM public.studio_service_images AS image
        WHERE image.service_id = service.id
        ORDER BY image.position
    );

    ALTER TABLE public.services
        ALTER COLUMN image_urls SET NOT NULL,
        ADD CONSTRAINT ck_services_image_urls
            CHECK (cardinality(image_urls) <= 3 AND array_position(image_urls, NULL) IS NULL);

    DROP TABLE public.studio_service_images;
END;
$migration$;

COMMIT;
