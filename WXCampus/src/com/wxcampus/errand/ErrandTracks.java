package com.wxcampus.errand;

import com.jfinal.plugin.activerecord.Model;

/**
 * mysql> desc errand_tracks;
+-----------+---------------+------+-----+-------------------+----------------+
| Field     | Type          | Null | Key | Default           | Extra          |
+-----------+---------------+------+-----+-------------------+----------------+
| tid       | int(10)       | NO   | PRI | NULL              | auto_increment |
| orderId   | int(10)       | NO   | MUL | NULL              |                |
| latitude  | decimal(10,7) | NO   |     | NULL              |                |
| longitude | decimal(10,7) | NO   |     | NULL              |                |
| addedDT   | timestamp     | NO   |     | CURRENT_TIMESTAMP |                |
+-----------+---------------+------+-----+-------------------+----------------+
 */
@SuppressWarnings("serial")
public class ErrandTracks extends Model<ErrandTracks>{
	
	public static final ErrandTracks dao = new ErrandTracks();

}
