-- Add missing published column expected by JDBCNotificationRepository (save/markPublished/findById).
-- Additive and backward-compatible: existing rows default to published = false.

ALTER TABLE public."notificationRepository"
    ADD COLUMN IF NOT EXISTS published boolean NOT NULL DEFAULT false;
