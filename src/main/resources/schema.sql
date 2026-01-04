
DROP TABLE IF EXISTS v_booking_revenue;
DROP VIEW IF EXISTS v_booking_revenue;

CREATE VIEW v_booking_revenue AS
SELECT
    b.id          AS booking_id,
    b.start_time  AS start_time,
    b.total_price AS total_price
FROM booking b
WHERE b.status = 'COMPLETED';
