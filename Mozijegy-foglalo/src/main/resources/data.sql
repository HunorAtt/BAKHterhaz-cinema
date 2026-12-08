INSERT INTO movie (title, duration_minutes, age_rating, poster_file)
SELECT v.title, v.duration_minutes, v.age_rating, v.poster_file
FROM (VALUES
    ('Bosszúállók: Doctor Doom ébredése', 151, 12, 'Doom.png'),
    ('Az éhezők viadala: Az aratás hajnala', 158, 16, 'Ehezok.png'),
    ('Az elrabolt lány', 151, 12, 'elrabolt.png'),
    ('28 évvel később – A csonttemplom', 109, 18, '28evvelkesobb.png')
) AS v(title, duration_minutes, age_rating, poster_file)
WHERE NOT EXISTS (SELECT 1 FROM movie m WHERE m.title = v.title);

INSERT INTO room (name, row_count, seats_per_row)
SELECT v.name, v.row_count, v.seats_per_row
FROM (VALUES
    ('Nagy terem', 7, 18),
    ('Kis terem', 4, 15)
) AS v(name, row_count, seats_per_row)
WHERE NOT EXISTS (SELECT 1 FROM room r WHERE r.name = v.name);

INSERT INTO screening (movie_id, room_id, start_time)
SELECT x.movie_id, x.room_id, x.start_time
FROM (
    SELECT m.id AS movie_id, r.id AS room_id,
           DATEADD('MINUTE', t.minutes, DATEADD('DAY', d.x, CAST(CURRENT_DATE AS TIMESTAMP))) AS start_time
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
    JOIN room r ON r.name = t.room_name
) x
WHERE NOT EXISTS (
    SELECT 1 FROM screening s
    WHERE s.movie_id = x.movie_id AND s.room_id = x.room_id AND s.start_time = x.start_time
);
