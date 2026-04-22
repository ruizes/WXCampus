package com.wxcampus.errand;

import com.jfinal.plugin.activerecord.Model;

/**
 * mysql> desc errand_reminders;
+---------+-------------+------+-----+-------------------+----------------+
| Field   | Type        | Null | Key | Default           | Extra          |
+---------+-------------+------+-----+-------------------+----------------+
| rid     | int(10)     | NO   | PRI | NULL              | auto_increment |
| orderId | int(10)     | NO   | MUL | NULL              |                |
| type    | varchar(20) | NO   |     | NULL              |                |
| content | text        | NO   |     | NULL              |                |
| addedDT | timestamp   | NO   |     | CURRENT_TIMESTAMP |                |
| isRead  | tinyint(1)  | YES  |     | 0                 |                |
+---------+-------------+------+-----+-------------------+----------------+
 * 
 * type: 'reminder'(提醒加钱), 'accepted'(已接单), 'completed'(已完成), 'cancelled'(已取消)
 */
@SuppressWarnings("serial")
public class ErrandReminders extends Model<ErrandReminders>{
	
	public static final ErrandReminders dao = new ErrandReminders();

}
