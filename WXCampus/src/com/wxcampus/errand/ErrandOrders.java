package com.wxcampus.errand;

import com.jfinal.plugin.activerecord.Model;

/**
 * mysql> desc errand_orders;
+------------------+---------------+------+-----+-------------------+----------------+
| Field            | Type          | Null | Key | Default           | Extra          |
+------------------+---------------+------+-----+-------------------+----------------+
| eid              | int(10)       | NO   | PRI | NULL              | auto_increment |
| orderNo          | varchar(255)  | NO   |     | NULL              |                |
| publisher        | int(10)       | NO   | MUL | NULL              |                |
| receiver         | int(10)       | YES  | MUL | NULL              |                |
| type             | varchar(20)   | NO   |     | NULL              |                |
| title            | varchar(255)  | NO   |     | NULL              |                |
| description      | text          | NO   |     | NULL              |                |
| reward           | decimal(10,2) | NO   |     | NULL              |                |
| pickupLocation   | varchar(255)  | NO   |     | NULL              |                |
| pickupLat        | decimal(10,7) | YES  |     | NULL              |                |
| pickupLng        | decimal(10,7) | YES  |     | NULL              |                |
| deliveryLocation | varchar(255)  | NO   |     | NULL              |                |
| deliveryLat      | decimal(10,7) | YES  |     | NULL              |                |
| deliveryLng      | decimal(10,7) | YES  |     | NULL              |                |
| contactName      | varchar(255)  | NO   |     | NULL              |                |
| contactTel       | varchar(255)  | NO   |     | NULL              |                |
| state            | int(1)        | NO   | MUL | 0                 |                |
| remark           | varchar(255)  | YES  |     | NULL              |                |
| addedDate        | date          | NO   |     | NULL              |                |
| addedTime        | time          | NO   |     | NULL              |                |
| acceptedTime     | datetime      | YES  |     | NULL              |                |
| completedTime    | datetime      | YES  |     | NULL              |                |
| reminderSent     | tinyint(1)    | YES  |     | 0                 |                |
+------------------+---------------+------+-----+-------------------+----------------+
 * 
 * state: 0=待接单, 1=已接单(配送中), 2=已完成, 3=已取消
 * type: '取快递', '买饭', '其他'
 */
@SuppressWarnings("serial")
public class ErrandOrders extends Model<ErrandOrders>{
	
	public static final ErrandOrders dao = new ErrandOrders();

}
