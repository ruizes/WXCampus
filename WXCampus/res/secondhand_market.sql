-- 二手市场相关表

-- 闲置物品分类表
DROP TABLE IF EXISTS `secondhand_categories`;
CREATE TABLE `secondhand_categories` (
  `cid` int(10) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL COMMENT '分类名称',
  `icon` varchar(255) DEFAULT NULL COMMENT '分类图标',
  `sort` int(5) DEFAULT 0 COMMENT '排序',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：1启用 0禁用',
  `addedDate` date NOT NULL,
  `addedTime` time NOT NULL,
  PRIMARY KEY (`cid`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

-- 插入默认分类
INSERT INTO `secondhand_categories` (`name`, `icon`, `sort`, `status`, `addedDate`, `addedTime`) VALUES
('二手书籍', '/imgs/book_icon.png', 1, 1, CURDATE(), CURTIME()),
('服装服饰', '/imgs/clothes_icon.png', 2, 1, CURDATE(), CURTIME()),
('电子产品', '/imgs/electronics_icon.png', 3, 1, CURDATE(), CURTIME()),
('学习用品', '/imgs/stationery_icon.png', 4, 1, CURDATE(), CURTIME()),
('生活用品', '/imgs/daily_icon.png', 5, 1, CURDATE(), CURTIME()),
('运动器材', '/imgs/sports_icon.png', 6, 1, CURDATE(), CURTIME()),
('数码配件', '/imgs/digital_icon.png', 7, 1, CURDATE(), CURTIME()),
('其他', '/imgs/other_icon.png', 8, 1, CURDATE(), CURTIME());

-- 闲置物品表
DROP TABLE IF EXISTS `secondhand_items`;
CREATE TABLE `secondhand_items` (
  `iid` int(10) NOT NULL AUTO_INCREMENT,
  `title` varchar(200) NOT NULL COMMENT '物品标题',
  `description` text COMMENT '物品描述',
  `price` decimal(10,2) NOT NULL COMMENT '原价',
  `currentPrice` decimal(10,2) NOT NULL COMMENT '当前价格（可议价后）',
  `category` int(10) NOT NULL COMMENT '分类ID',
  `images` text COMMENT '物品图片，多个用逗号分隔',
  `publisher` int(10) NOT NULL COMMENT '发布者用户ID',
  `location` int(10) NOT NULL COMMENT '所在校区/区域',
  `condition` varchar(50) DEFAULT NULL COMMENT '新旧程度：全新、几乎全新、轻微使用、明显使用',
  `isNegotiable` tinyint(1) DEFAULT 1 COMMENT '是否可议价：1是 0否',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：1在售 2已预定 3已售出 0下架',
  `viewCount` int(10) DEFAULT 0 COMMENT '浏览次数',
  `addedDate` date NOT NULL,
  `addedTime` time NOT NULL,
  `updatedDate` date DEFAULT NULL,
  `updatedTime` time DEFAULT NULL,
  PRIMARY KEY (`iid`),
  KEY `category` (`category`),
  KEY `publisher` (`publisher`),
  KEY `location` (`location`),
  KEY `status` (`status`),
  CONSTRAINT `sh_item_cat_fk` FOREIGN KEY (`category`) REFERENCES `secondhand_categories` (`cid`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `sh_item_user_fk` FOREIGN KEY (`publisher`) REFERENCES `user` (`uid`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `sh_item_area_fk` FOREIGN KEY (`location`) REFERENCES `areas` (`aid`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

-- 议价记录表
DROP TABLE IF EXISTS `secondhand_negotiations`;
CREATE TABLE `secondhand_negotiations` (
  `nid` int(10) NOT NULL AUTO_INCREMENT,
  `itemId` int(10) NOT NULL COMMENT '物品ID',
  `buyerId` int(10) NOT NULL COMMENT '买家用户ID',
  `sellerId` int(10) NOT NULL COMMENT '卖家用户ID',
  `offerPrice` decimal(10,2) NOT NULL COMMENT '买家出价',
  `originalPrice` decimal(10,2) NOT NULL COMMENT '卖家原价',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0等待回复 1卖家同意 2卖家拒绝 3买家取消',
  `message` text COMMENT '买家留言',
  `replyMessage` text COMMENT '卖家回复',
  `addedDate` date NOT NULL,
  `addedTime` time NOT NULL,
  `replyDate` date DEFAULT NULL,
  `replyTime` time DEFAULT NULL,
  PRIMARY KEY (`nid`),
  KEY `itemId` (`itemId`),
  KEY `buyerId` (`buyerId`),
  KEY `sellerId` (`sellerId`),
  CONSTRAINT `sh_neg_item_fk` FOREIGN KEY (`itemId`) REFERENCES `secondhand_items` (`iid`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `sh_neg_buyer_fk` FOREIGN KEY (`buyerId`) REFERENCES `user` (`uid`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `sh_neg_seller_fk` FOREIGN KEY (`sellerId`) REFERENCES `user` (`uid`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

-- 二手订单表
DROP TABLE IF EXISTS `secondhand_orders`;
CREATE TABLE `secondhand_orders` (
  `oid` int(10) NOT NULL AUTO_INCREMENT,
  `orderNo` varchar(50) NOT NULL COMMENT '订单号',
  `itemId` int(10) NOT NULL COMMENT '物品ID',
  `buyerId` int(10) NOT NULL COMMENT '买家用户ID',
  `sellerId` int(10) NOT NULL COMMENT '卖家用户ID',
  `negotiationId` int(10) DEFAULT NULL COMMENT '议价记录ID（如果是议价交易）',
  `itemName` varchar(200) NOT NULL COMMENT '物品名称',
  `itemImage` varchar(255) DEFAULT NULL COMMENT '物品图片',
  `price` decimal(10,2) NOT NULL COMMENT '成交价格',
  `location` int(10) NOT NULL COMMENT '交易地点区域',
  `contactWay` varchar(100) DEFAULT NULL COMMENT '联系方式',
  `meetingPlace` varchar(200) DEFAULT NULL COMMENT '约定见面地点',
  `buyerMessage` text COMMENT '买家留言',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0待确认 1卖家确认 2买家验货中 3已完成 4已取消 5买家申请退款 6卖家拒绝退款 7退款成功',
  `addedDate` date NOT NULL,
  `addedTime` time NOT NULL,
  `confirmedDate` date DEFAULT NULL COMMENT '卖家确认时间',
  `confirmedTime` time DEFAULT NULL,
  `inspectedDate` date DEFAULT NULL COMMENT '验货时间',
  `inspectedTime` time DEFAULT NULL,
  `completedDate` date DEFAULT NULL COMMENT '完成时间',
  `completedTime` time DEFAULT NULL,
  `canceledDate` date DEFAULT NULL,
  `canceledTime` time DEFAULT NULL,
  `cancelReason` text COMMENT '取消原因',
  PRIMARY KEY (`oid`),
  UNIQUE KEY `orderNo` (`orderNo`),
  KEY `itemId` (`itemId`),
  KEY `buyerId` (`buyerId`),
  KEY `sellerId` (`sellerId`),
  KEY `location` (`location`),
  KEY `negotiationId` (`negotiationId`),
  CONSTRAINT `sh_order_item_fk` FOREIGN KEY (`itemId`) REFERENCES `secondhand_items` (`iid`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `sh_order_buyer_fk` FOREIGN KEY (`buyerId`) REFERENCES `user` (`uid`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `sh_order_seller_fk` FOREIGN KEY (`sellerId`) REFERENCES `user` (`uid`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `sh_order_area_fk` FOREIGN KEY (`location`) REFERENCES `areas` (`aid`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `sh_order_neg_fk` FOREIGN KEY (`negotiationId`) REFERENCES `secondhand_negotiations` (`nid`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

-- 订单消息/聊天记录表（用于买卖双方沟通）
DROP TABLE IF EXISTS `secondhand_messages`;
CREATE TABLE `secondhand_messages` (
  `mid` int(10) NOT NULL AUTO_INCREMENT,
  `orderId` int(10) NOT NULL COMMENT '订单ID',
  `senderId` int(10) NOT NULL COMMENT '发送者用户ID',
  `receiverId` int(10) NOT NULL COMMENT '接收者用户ID',
  `content` text NOT NULL COMMENT '消息内容',
  `type` tinyint(1) DEFAULT 0 COMMENT '消息类型：0文字 1图片',
  `isRead` tinyint(1) DEFAULT 0 COMMENT '是否已读：0未读 1已读',
  `addedDate` date NOT NULL,
  `addedTime` time NOT NULL,
  PRIMARY KEY (`mid`),
  KEY `orderId` (`orderId`),
  KEY `senderId` (`senderId`),
  KEY `receiverId` (`receiverId`),
  CONSTRAINT `sh_msg_order_fk` FOREIGN KEY (`orderId`) REFERENCES `secondhand_orders` (`oid`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `sh_msg_sender_fk` FOREIGN KEY (`senderId`) REFERENCES `user` (`uid`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `sh_msg_receiver_fk` FOREIGN KEY (`receiverId`) REFERENCES `user` (`uid`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;
