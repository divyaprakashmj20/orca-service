-- Review and approve before production. No backfill and no row rewrite.
BEGIN;
SET LOCAL lock_timeout = '3s';
ALTER TABLE public.hotels ADD COLUMN IF NOT EXISTS timezone varchar(255);
COMMIT;
