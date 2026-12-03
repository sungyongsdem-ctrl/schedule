ALTER TABLE schedules
    DROP FOREIGN KEY fk_schedules_created_by;

ALTER TABLE schedule_participants
    DROP FOREIGN KEY fk_schedule_participants_user;

ALTER TABLE payment_infos
    DROP FOREIGN KEY fk_payment_infos_user;
