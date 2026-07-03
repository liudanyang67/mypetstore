-- ============================================================
-- MyPetStore 数据库初始化脚本
-- 适用于 MySQL 8.0，由 Docker 容器首次启动时自动执行
-- ============================================================

CREATE DATABASE IF NOT EXISTS mypetstore
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE mypetstore;

-- ============================================================
-- 1. 建表
-- ============================================================

-- 登录凭证表
CREATE TABLE IF NOT EXISTS SIGNON (
    USERNAME VARCHAR(25) NOT NULL,
    PASSWORD VARCHAR(25) NOT NULL,
    PRIMARY KEY (USERNAME)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 用户账户表
CREATE TABLE IF NOT EXISTS ACCOUNT (
    USERID    VARCHAR(25)  NOT NULL,
    EMAIL     VARCHAR(80)  NOT NULL,
    FIRSTNAME VARCHAR(25)  NOT NULL,
    LASTNAME  VARCHAR(25)  NOT NULL,
    STATUS    INT          DEFAULT 1,
    ADDR1     VARCHAR(80)  NOT NULL,
    ADDR2     VARCHAR(80),
    CITY      VARCHAR(25)  NOT NULL,
    STATE     VARCHAR(25)  NOT NULL,
    ZIP       VARCHAR(20)  NOT NULL,
    COUNTRY   VARCHAR(20)  NOT NULL,
    PHONE     VARCHAR(80)  NOT NULL,
    ROLE      VARCHAR(10)  DEFAULT 'user',
    PRIMARY KEY (USERID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 用户偏好配置表
CREATE TABLE IF NOT EXISTS PROFILE (
    USERID      VARCHAR(25) NOT NULL,
    LANGPREF    VARCHAR(10) NOT NULL,
    FAVCATEGORY VARCHAR(25),
    MYLISTOPT   TINYINT(1),
    BANNEROPT   TINYINT(1),
    PRIMARY KEY (USERID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 横幅广告数据表
CREATE TABLE IF NOT EXISTS BANNERDATA (
    FAVCATEGORY VARCHAR(25) NOT NULL,
    BANNERNAME  VARCHAR(255),
    PRIMARY KEY (FAVCATEGORY)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 商品分类表
CREATE TABLE IF NOT EXISTS CATEGORY (
    CATID VARCHAR(10)  NOT NULL,
    NAME  VARCHAR(25)  NOT NULL,
    DESCN VARCHAR(255),
    PRIMARY KEY (CATID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 商品表
CREATE TABLE IF NOT EXISTS PRODUCT (
    PRODUCTID VARCHAR(10)  NOT NULL,
    NAME      VARCHAR(25)  NOT NULL,
    DESCN     VARCHAR(255),
    CATEGORY  VARCHAR(10)  NOT NULL,
    PRIMARY KEY (PRODUCTID),
    KEY IX_PRODUCT_CATEGORY (CATEGORY),
    CONSTRAINT FK_PRODUCT_CATEGORY FOREIGN KEY (CATEGORY) REFERENCES CATEGORY (CATID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 商品明细表
CREATE TABLE IF NOT EXISTS ITEM (
    ITEMID    VARCHAR(10)    NOT NULL,
    PRODUCTID VARCHAR(10)    NOT NULL,
    LISTPRICE DECIMAL(10,2),
    UNITCOST  DECIMAL(10,2),
    SUPPLIER  INT,
    STATUS    VARCHAR(2),
    ATTR1     VARCHAR(255),
    ATTR2     VARCHAR(255),
    ATTR3     VARCHAR(255),
    ATTR4     VARCHAR(255),
    ATTR5     VARCHAR(255),
    PRIMARY KEY (ITEMID),
    KEY IX_ITEM_PRODUCT (PRODUCTID),
    CONSTRAINT FK_ITEM_PRODUCT FOREIGN KEY (PRODUCTID) REFERENCES PRODUCT (PRODUCTID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 库存表
CREATE TABLE IF NOT EXISTS INVENTORY (
    ITEMID VARCHAR(10) NOT NULL,
    QTY    INT         NOT NULL,
    PRIMARY KEY (ITEMID),
    CONSTRAINT FK_INVENTORY_ITEM FOREIGN KEY (ITEMID) REFERENCES ITEM (ITEMID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 购物车表
CREATE TABLE IF NOT EXISTS CART (
    USERID   VARCHAR(25) NOT NULL,
    ITEMID   VARCHAR(10) NOT NULL,
    QUANTITY INT         NOT NULL DEFAULT 1,
    STATE    VARCHAR(10) DEFAULT 'exist',
    PRIMARY KEY (USERID, ITEMID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 订单表
CREATE TABLE IF NOT EXISTS ORDERS (
    ORDERID          INT            NOT NULL,
    USERID           VARCHAR(25)    NOT NULL,
    ORDERDATE        DATETIME       NOT NULL,
    SHIPADDR1        VARCHAR(80)    NOT NULL,
    SHIPADDR2        VARCHAR(80),
    SHIPCITY         VARCHAR(25)    NOT NULL,
    SHIPSTATE        VARCHAR(25)    NOT NULL,
    SHIPZIP          VARCHAR(20)    NOT NULL,
    SHIPCOUNTRY      VARCHAR(20)    NOT NULL,
    BILLADDR1        VARCHAR(80)    NOT NULL,
    BILLADDR2        VARCHAR(80),
    BILLCITY         VARCHAR(25)    NOT NULL,
    BILLSTATE        VARCHAR(25)    NOT NULL,
    BILLZIP          VARCHAR(20)    NOT NULL,
    BILLCOUNTRY      VARCHAR(20)    NOT NULL,
    COURIER          VARCHAR(80)    NOT NULL,
    TOTALPRICE       DECIMAL(10,2)  NOT NULL,
    BILLTOFIRSTNAME  VARCHAR(25)    NOT NULL,
    BILLTOLASTNAME   VARCHAR(25)    NOT NULL,
    SHIPTOFIRSTNAME  VARCHAR(25)    NOT NULL,
    SHIPTOLASTNAME   VARCHAR(25)    NOT NULL,
    CREDITCARD       VARCHAR(80)    NOT NULL,
    EXPDATE          VARCHAR(7)     NOT NULL,
    CARDTYPE         VARCHAR(80)    NOT NULL,
    LOCALE           VARCHAR(80)    NOT NULL,
    PRIMARY KEY (ORDERID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 订单状态表
CREATE TABLE IF NOT EXISTS ORDERSTATUS (
    ORDERID   INT         NOT NULL,
    LINENUM   INT         NOT NULL,
    TIMESTAMP DATETIME    NOT NULL,
    STATUS    VARCHAR(20) NOT NULL,
    PRIMARY KEY (ORDERID, LINENUM),
    CONSTRAINT FK_ORDERSTATUS_ORDER FOREIGN KEY (ORDERID) REFERENCES ORDERS (ORDERID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 订单明细表
CREATE TABLE IF NOT EXISTS LINEITEM (
    ORDERID   INT           NOT NULL,
    LINENUM   INT           NOT NULL,
    ITEMID    VARCHAR(10)   NOT NULL,
    QUANTITY  INT           NOT NULL,
    UNITPRICE DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (ORDERID, LINENUM),
    CONSTRAINT FK_LINEITEM_ORDER FOREIGN KEY (ORDERID) REFERENCES ORDERS (ORDERID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 用户操作日志表
CREATE TABLE IF NOT EXISTS USERLOG (
    LOGID         INT          NOT NULL AUTO_INCREMENT,
    USERNAME      VARCHAR(25),
    ACTIONTYPE    VARCHAR(50),
    ACTIONCONTENT VARCHAR(255),
    IPADDRESS     VARCHAR(50),
    USERAGENT     VARCHAR(500),
    ACTIONTIME    DATETIME     DEFAULT CURRENT_TIMESTAMP,
    SESSIONID     VARCHAR(100),
    REQUESTURL    VARCHAR(255),
    REQUESTPARAMS VARCHAR(500),
    PRIMARY KEY (LOGID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- ============================================================
-- 2. 初始化数据 — 分类
-- ============================================================

INSERT INTO CATEGORY (CATID, NAME, DESCN) VALUES
('FISH',   '鱼类',   '各种观赏鱼和宠物鱼'),
('DOGS',   '犬类',   '各种品种的宠物犬'),
('CATS',   '猫类',   '各种品种的宠物猫'),
('REPTILES','爬行类','蜥蜴、蛇等爬行动物'),
('BIRDS',  '鸟类',   '各种宠物鸟和观赏鸟');

-- ============================================================
-- 3. 初始化数据 — 商品
-- ============================================================

INSERT INTO PRODUCT (PRODUCTID, NAME, DESCN, CATEGORY) VALUES
('FI-SW-01', '金鱼',     '温顺好养的观赏金鱼',       'FISH'),
('FI-SW-02', '锦鲤',     '色彩斑斓的锦鲤',           'FISH'),
('FI-FW-01', '热带鱼',   '色彩鲜艳的热带淡水鱼',     'FISH'),
('FI-FW-02', '斗鱼',     '漂亮的泰国斗鱼',           'FISH'),
('K9-BD-01', '金毛犬',   '友善聪明的金毛寻回犬',     'DOGS'),
('K9-BD-02', '拉布拉多', '温顺忠诚的拉布拉多犬',     'DOGS'),
('K9-PO-02', '贵宾犬',   '聪明活泼的贵宾犬',         'DOGS'),
('K9-DL-01', '德国牧羊犬','勇敢忠诚的德国牧羊犬',    'DOGS'),
('FL-DLH-02','波斯猫',   '优雅的长毛波斯猫',         'CATS'),
('FL-DSH-01','英国短毛猫','圆脸胖身的英短猫',         'CATS'),
('FL-DLH-01','布偶猫',   '温柔的大型长毛猫',         'CATS'),
('RP-SN-01', '球蟒',     '温顺的宠物球蟒',           'REPTILES'),
('RP-LI-02', '绿鬣蜥',   '常见的宠物蜥蜴',           'REPTILES'),
('AV-CB-01', '虎皮鹦鹉', '活泼好动的虎皮鹦鹉',       'BIRDS'),
('AV-SB-02', '金丝雀',   '歌声悦耳的金丝雀',         'BIRDS');

-- ============================================================
-- 4. 初始化数据 — 商品明细 (ITEM)
-- ============================================================

INSERT INTO ITEM (ITEMID, PRODUCTID, LISTPRICE, UNITCOST, SUPPLIER, STATUS, ATTR1) VALUES
('EST-1',  'FI-SW-01',  16.50,  10.00, 1, 'P', '小型'),
('EST-2',  'FI-SW-01',  18.50,  12.00, 1, 'P', '大型'),
('EST-3',  'FI-SW-02',  58.00,  40.00, 1, 'P', '红白'),
('EST-4',  'FI-SW-02',  68.00,  50.00, 1, 'P', '三色'),
('EST-5',  'FI-FW-01',  25.00,  15.00, 1, 'P', '孔雀鱼'),
('EST-6',  'FI-FW-01',  35.00,  22.00, 1, 'P', '灯鱼'),
('EST-7',  'FI-FW-02',  45.00,  30.00, 1, 'P', '半月斗鱼'),
('EST-8',  'K9-BD-01',  1500.00,1000.00,1, 'P', '公'),
('EST-9',  'K9-BD-01',  1800.00,1200.00,1, 'P', '母'),
('EST-10', 'K9-BD-02',  1200.00,800.00, 1, 'P', '公'),
('EST-11', 'K9-BD-02',  1400.00,950.00, 1, 'P', '母'),
('EST-12', 'K9-PO-02',  2000.00,1400.00,1, 'P', '白色'),
('EST-13', 'K9-DL-01',  2500.00,1800.00,1, 'P', '公'),
('EST-14', 'K9-DL-01',  2800.00,2000.00,1, 'P', '母'),
('EST-15', 'FL-DLH-02', 3000.00,2200.00,1, 'P', '白色'),
('EST-16', 'FL-DSH-01', 2500.00,1800.00,1, 'P', '蓝灰色'),
('EST-17', 'FL-DLH-01', 5000.00,3500.00,1, 'P', '海豹色'),
('EST-18', 'RP-SN-01',  280.00, 200.00, 1, 'P', '幼年'),
('EST-19', 'RP-LI-02',  150.00, 100.00, 1, 'P', '成年'),
('EST-20', 'AV-CB-01',  80.00,  50.00,  1, 'P', '绿色'),
('EST-21', 'AV-SB-02',  120.00, 80.00,  1, 'P', '黄色');

-- ============================================================
-- 5. 初始化数据 — 库存
-- ============================================================

INSERT INTO INVENTORY (ITEMID, QTY) VALUES
('EST-1', 100), ('EST-2', 80), ('EST-3', 30), ('EST-4', 25),
('EST-5', 60), ('EST-6', 45), ('EST-7', 35),
('EST-8', 15), ('EST-9', 12), ('EST-10', 20), ('EST-11', 18),
('EST-12', 10), ('EST-13', 8), ('EST-14', 6),
('EST-15', 5), ('EST-16', 8), ('EST-17', 3),
('EST-18', 12), ('EST-19', 10),
('EST-20', 25), ('EST-21', 20);

-- ============================================================
-- 6. 初始化数据 — 横幅广告
-- ============================================================

INSERT INTO BANNERDATA (FAVCATEGORY, BANNERNAME) VALUES
('FISH',    '<img src="/images/fish_icon.gif" alt="Fish">'),
('DOGS',    '<img src="/images/dogs_icon.gif" alt="Dogs">'),
('CATS',    '<img src="/images/cats_icon.gif" alt="Cats">'),
('REPTILES','<img src="/images/reptiles_icon.gif" alt="Reptiles">'),
('BIRDS',   '<img src="/images/birds_icon.gif" alt="Birds">');

-- ============================================================
-- 7. 初始化数据 — 管理员账号
--    用户名: admin  密码: admin123
-- ============================================================

INSERT INTO SIGNON (USERNAME, PASSWORD) VALUES ('admin', 'admin123');

INSERT INTO ACCOUNT (USERID, EMAIL, FIRSTNAME, LASTNAME, STATUS, ADDR1, ADDR2, CITY, STATE, ZIP, COUNTRY, PHONE, ROLE)
VALUES ('admin', 'admin@mypetstore.com', '系统', '管理员', 1, '长沙市岳麓区', '', '长沙', '湖南', '410083', '中国', '13800000000', 'admin');

INSERT INTO PROFILE (USERID, LANGPREF, FAVCATEGORY, MYLISTOPT, BANNEROPT)
VALUES ('admin', 'chinese', 'DOGS', 1, 1);

-- ============================================================
-- 8. 初始化数据 — 测试用户
--    用户名: user1  密码: user123
-- ============================================================

INSERT INTO SIGNON (USERNAME, PASSWORD) VALUES ('user1', 'user123');

INSERT INTO ACCOUNT (USERID, EMAIL, FIRSTNAME, LASTNAME, STATUS, ADDR1, ADDR2, CITY, STATE, ZIP, COUNTRY, PHONE, ROLE)
VALUES ('user1', 'user1@mypetstore.com', '测试', '用户', 1, '北京市海淀区', '', '北京', '北京', '100084', '中国', '13900000001', 'user');

INSERT INTO PROFILE (USERID, LANGPREF, FAVCATEGORY, MYLISTOPT, BANNEROPT)
VALUES ('user1', 'chinese', 'CATS', 1, 1);
