-- Secondhand market tables (English version)

-- Categories table
DROP TABLE IF EXISTS `secondhand_categories`;
CREATE TABLE `secondhand_categories` (
  `cid` int(10) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `icon` varchar(255) DEFAULT NULL,
  `sort` int(5) DEFAULT 0,
  `status` tinyint(1) DEFAULT 1,
  `addedDate` date NOT NULL,
  `addedTime` time NOT NULL,
  PRIMARY KEY (`cid`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

-- Insert default categories
INSERT INTO `secondhand_categories` (`name`, `icon`, `sort`, `status`, `addedDate`, `addedTime`) VALUES
('Books', '/imgs/aaa.png', 1, 1, CURDATE(), CURTIME()),
('Clothing', '/imgs/aaa.png', 2, 1, CURDATE(), CURTIME()),
('Electronics', '/imgs/aaa.png', 3, 1, CURDATE(), CURTIME()),
('Study Supplies', '/imgs/aaa.png', 4, 1, CURDATE(), CURTIME()),
('Daily Items', '/imgs/aaa.png', 5, 1, CURDATE(), CURTIME()),
('Sports', '/imgs/aaa.png', 6, 1, CURDATE(), CURTIME()),
('Digital Accessories', '/imgs/aaa.png', 7, 1, CURDATE(), CURTIME()),
('Other', '/imgs/aaa.png', 8, 1, CURDATE(), CURTIME());

-- Items table
DROP TABLE IF EXISTS `secondhand_items`;
CREATE TABLE `secondhand_items` (
  `iid` int(10) NOT NULL AUTO_INCREMENT,
  `title` varchar(200) NOT NULL,
  `description` text,
  `price` decimal(10,2) NOT NULL,
  `currentPrice` decimal(10,2) NOT NULL,
  `category` int(10) NOT NULL,
  `images` text,
  `publisher` int(10) NOT NULL,
  `location` int(10) NOT NULL,
  `item_condition` varchar(50) DEFAULT NULL,
  `isNegotiable` tinyint(1) DEFAULT 1,
  `status` tinyint(1) DEFAULT 1,
  `viewCount` int(10) DEFAULT 0,
  `addedDate` date NOT NULL,
  `addedTime` time NOT NULL,
  `updatedDate` date DEFAULT NULL,
  `updatedTime` time DEFAULT NULL,
  PRIMARY KEY (`iid`),
  KEY `category` (`category`),
  KEY `publisher` (`publisher`),
  KEY `location` (`location`),
  KEY `status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

-- Negotiations table
DROP TABLE IF EXISTS `secondhand_negotiations`;
CREATE TABLE `secondhand_negotiations` (
  `nid` int(10) NOT NULL AUTO_INCREMENT,
  `itemId` int(10) NOT NULL,
  `buyerId` int(10) NOT NULL,
  `sellerId` int(10) NOT NULL,
  `offerPrice` decimal(10,2) NOT NULL,
  `originalPrice` decimal(10,2) NOT NULL,
  `status` tinyint(1) DEFAULT 0,
  `message` text,
  `replyMessage` text,
  `addedDate` date NOT NULL,
  `addedTime` time NOT NULL,
  `replyDate` date DEFAULT NULL,
  `replyTime` time DEFAULT NULL,
  PRIMARY KEY (`nid`),
  KEY `itemId` (`itemId`),
  KEY `buyerId` (`buyerId`),
  KEY `sellerId` (`sellerId`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

-- Orders table
DROP TABLE IF EXISTS `secondhand_orders`;
CREATE TABLE `secondhand_orders` (
  `oid` int(10) NOT NULL AUTO_INCREMENT,
  `orderNo` varchar(50) NOT NULL,
  `itemId` int(10) NOT NULL,
  `buyerId` int(10) NOT NULL,
  `sellerId` int(10) NOT NULL,
  `negotiationId` int(10) DEFAULT NULL,
  `itemName` varchar(200) NOT NULL,
  `itemImage` varchar(255) DEFAULT NULL,
  `price` decimal(10,2) NOT NULL,
  `location` int(10) NOT NULL,
  `contactWay` varchar(100) DEFAULT NULL,
  `meetingPlace` varchar(200) DEFAULT NULL,
  `buyerMessage` text,
  `status` tinyint(1) DEFAULT 0,
  `addedDate` date NOT NULL,
  `addedTime` time NOT NULL,
  `confirmedDate` date DEFAULT NULL,
  `confirmedTime` time DEFAULT NULL,
  `inspectedDate` date DEFAULT NULL,
  `inspectedTime` time DEFAULT NULL,
  `completedDate` date DEFAULT NULL,
  `completedTime` time DEFAULT NULL,
  `canceledDate` date DEFAULT NULL,
  `canceledTime` time DEFAULT NULL,
  `cancelReason` text,
  PRIMARY KEY (`oid`),
  UNIQUE KEY `orderNo` (`orderNo`),
  KEY `itemId` (`itemId`),
  KEY `buyerId` (`buyerId`),
  KEY `sellerId` (`sellerId`),
  KEY `location` (`location`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

-- Messages table
DROP TABLE IF EXISTS `secondhand_messages`;
CREATE TABLE `secondhand_messages` (
  `mid` int(10) NOT NULL AUTO_INCREMENT,
  `orderId` int(10) NOT NULL,
  `senderId` int(10) NOT NULL,
  `receiverId` int(10) NOT NULL,
  `content` text NOT NULL,
  `msg_type` tinyint(1) DEFAULT 0,
  `isRead` tinyint(1) DEFAULT 0,
  `addedDate` date NOT NULL,
  `addedTime` time NOT NULL,
  PRIMARY KEY (`mid`),
  KEY `orderId` (`orderId`),
  KEY `senderId` (`senderId`),
  KEY `receiverId` (`receiverId`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8;

-- Insert some sample data
INSERT INTO `secondhand_items` (`title`, `description`, `price`, `currentPrice`, `category`, `images`, `publisher`, `location`, `item_condition`, `isNegotiable`, `status`, `viewCount`, `addedDate`, `addedTime`) VALUES
('Used iPad Air 2 64GB', 'Good condition, no scratches, works perfectly', 1200.00, 800.00, 3, '/imgs/aaa.png', 1, 1, 'Like New', 1, 1, 25, CURDATE(), CURTIME()),
('Java Programming Book 4th Edition', 'Used but in good condition, some highlights', 89.00, 35.00, 1, '/imgs/aaa.png', 1, 1, 'Slightly Used', 1, 1, 18, CURDATE(), CURTIME()),
('Nike Running Shoes Size 42', 'Worn only a few times, very comfortable', 699.00, 200.00, 6, '/imgs/aaa.png', 1, 1, 'Like New', 1, 1, 32, CURDATE(), CURTIME()),
('Wireless Bluetooth Earbuds', 'Good sound quality, battery lasts 4 hours', 299.00, 99.00, 7, '/imgs/aaa.png', 1, 1, 'Slightly Used', 1, 1, 15, CURDATE(), CURTIME()),
('Desk Lamp LED', 'Adjustable brightness, USB powered', 159.00, 50.00, 4, '/imgs/aaa.png', 1, 1, 'Good Condition', 0, 1, 10, CURDATE(), CURTIME()),
('Backpack Black', 'Multiple compartments, waterproof material', 399.00, 120.00, 5, '/imgs/aaa.png', 1, 1, 'Like New', 1, 1, 22, CURDATE(), CURTIME());
