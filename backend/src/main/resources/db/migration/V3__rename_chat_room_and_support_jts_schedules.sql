RENAME TABLE jts.chat_rooms TO jts.chat_room;

ALTER TABLE jts.chat_room
    DROP FOREIGN KEY fk_chat_rooms_schedule,
    DROP INDEX uk_chat_rooms_schedule,
    ADD UNIQUE KEY uk_chat_room_schedule (schedule_id);
