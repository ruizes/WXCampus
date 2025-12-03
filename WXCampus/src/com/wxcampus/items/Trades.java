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
| state        | int(1)        | NO   |     | NULL    |    state=0表示正在派送     =1 表示已完成的订单              |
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
	
	// 订单状态常量
	public static final int STATE_WAIT_PAY = 2; // 等待支付
	public static final int STATE_WAIT_ACCEPT = 0; // 等待接单（原正在派送，调整为更清晰的状态）
	public static final int STATE_DELIVERING = 3; // 配送中
	public static final int STATE_COMPLETED = 1; // 已完成
	public static final int STATE_CANCELED = 4; // 已取消

	// 获取订单状态的中文描述
	public String getStateDesc() {
		int state = getInt("state");
		switch (state) {
		case STATE_WAIT_PAY:
			return "等待支付";
		case STATE_WAIT_ACCEPT:
			return "等待接单";
		case STATE_DELIVERING:
			return "配送中";
		case STATE_COMPLETED:
			return "已完成";
		case STATE_CANCELED:
			return "已取消";
		default:
			return "未知状态";
		}
	}

}
