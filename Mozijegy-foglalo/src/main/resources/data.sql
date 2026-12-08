INSERT INTO movie (title, duration_minutes, age_rating, poster_file) VALUES ('Bosszúállók: Doctor Doom ébredése', 151, 12, 'Doom.png');
INSERT INTO movie (title, duration_minutes, age_rating, poster_file) VALUES ('Az éhezők viadala: Az aratás hajnala', 158, 16, 'Ehezok.png');
INSERT INTO movie (title, duration_minutes, age_rating, poster_file) VALUES ('Az elrabolt lány', 151, 12, 'elrabolt.png');
INSERT INTO movie (title, duration_minutes, age_rating, poster_file) VALUES ('28 évvel később – A csonttemplom', 109, 18, '28evvelkesobb.png');

INSERT INTO room (name, row_count, seats_per_row) VALUES ('Nagy terem', 7, 18);
INSERT INTO room (name, row_count, seats_per_row) VALUES ('Kis terem', 4, 15);

INSERT INTO screening (movie_id, room_id, start_time)
SELECT m.id, r.id, DATEADD('MINUTE', t.minutes, DATEADD('DAY', d.x, CAST(CURRENT_DATE AS TIMESTAMP)))
FROM SYSTEM_RANGE(0, 6) d
JOIN (VALUES
    ('Bosszúállók: Doctor Doom ébredése', 'Nagy terem', 870),
    ('Bosszúállók: Doctor Doom ébredése', 'Kis terem', 1050),
    ('Bosszúállók: Doctor Doom ébredése', 'Nagy terem', 1170),
    ('Bosszúállók: Doctor Doom ébredése', 'Kis terem', 1260),
    ('Az éhezők viadala: Az aratás hajnala', 'Nagy terem', 870),
    ('Az éhezők viadala: Az aratás hajnala', 'Kis terem', 1050),
    ('Az éhezők viadala: Az aratás hajnala', 'Nagy terem', 1170),
    ('Az éhezők viadala: Az aratás hajnala', 'Kis terem', 1260),
    ('Az elrabolt lány', 'Nagy terem', 870),
    ('Az elrabolt lány', 'Kis terem', 1050),
    ('Az elrabolt lány', 'Nagy terem', 1170),
    ('28 évvel később – A csonttemplom', 'Nagy terem', 1170),
    ('28 évvel később – A csonttemplom', 'Nagy terem', 1260),
    ('28 évvel később – A csonttemplom', 'Kis terem', 1380)
) AS t(title, room_name, minutes) ON 1 = 1
JOIN movie m ON m.title = t.title
JOIN room r ON r.name = t.room_name;
