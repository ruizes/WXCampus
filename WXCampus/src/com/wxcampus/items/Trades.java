package com.wxcampus.items;

import com.jfinal.plugin.activerecord.Model;

/**
 * mysql> desc trades;
+--------------+---------------+------+-----+---------+----------------+
| Field        | Type          | Null | Key | Default | Extra          |
+--------------+---------------+------+-----+---------+----------------+
| tid          | int(10)       | NO   | PRI | NULL    | auto_increment |
| rid          | int(10)       | NO   |     | NULL    |                |
| customer     | int(10)       | NO   |     | NULL    |                |
| seller       | int(10)       | NO   |     | NULL    |                |
| location     | int(10)       | NO   |     | NULL    |                |
| item         | int(10)       | NO   |     | NULL    |                |
| price        | decimal(10,2) | NO   |     | NULL    |                |
| orderNum     | int(5)        | NO   |     | NULL    |                |
| state        | int(1)        | NO   |     | NULL    |    state=0:等待接单   =1:正在配送   =2:已送达   =3:等待支付              |
| addedDate    | date          | NO   |     | NULL    |                |
| addedTime    | time          | NO   |     | NULL    |                |
| finishedDate | date          | YES  |     | NULL    |                |
| finishedTime | time          | YES  |     | NULL    |                |
+--------------+---------------+------+-----+---------+----------------+
 * @author Potato
 *
 */
@SuppressWarnings("serial")
public class Trades extends Model<Trades>{
	
	public static final Trades dao=new Trades();
	
	// 获取订单状态名称
	public String getStateName() {
		int state = getInt("state");
		switch (state) {
			case 0:
				return "等待接单";
			case 1:
				return "正在配送";
			case 2:
				return "已送达";
			case 3:
				return "等待支付";
			default:
				return "未知状态";
		}
	}

}
