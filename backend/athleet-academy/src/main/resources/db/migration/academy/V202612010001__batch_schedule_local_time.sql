-- Training times are wall-clock times at the academy. Until now they were written through hibernate.jdbc.time_zone=UTC
-- by a server running in Asia/Kolkata, so 16:00 was stored as 10:30 (shifted by -05:30). BatchSlot now stores LocalTime
-- unchanged, so move the existing values back to the time that was entered. time + interval wraps past midnight.
-- Assumes every existing row was written by a server in Asia/Kolkata (true for all environments so far).
update batch_schedule
   set start_time = start_time + interval '5 hours 30 minutes',
       end_time   = end_time   + interval '5 hours 30 minutes';
