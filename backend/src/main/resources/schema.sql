-- ============================================
-- 数据库初始化脚本
-- ============================================

CREATE DATABASE IF NOT EXISTS web_system DEFAULT CHARACTER SET utf8;
USE web_system;

-- 1. 登录用户表 (userT)
CREATE TABLE IF NOT EXISTS `userT` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  `password` varchar(255) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `birthday` datetime DEFAULT NULL,
  `money` float DEFAULT NULL,
  `avatar` LONGTEXT DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8;

-- 兼容迁移：如果表已存在但 avatar 列不是 LONGTEXT，则修改
ALTER TABLE `userT` MODIFY COLUMN `avatar` LONGTEXT DEFAULT NULL;

-- 插入测试用的登录用户数据（密码为 123456 的双层 MD5 值）
-- 前端 md5("123456") = e10adc3949ba59abbe56e057f20f883e
-- 后端 Md5Util.encrypt(e10adc3949ba59abbe56e057f20f883e) = 14e1b600b1fd579f47433b88e8d85291
INSERT IGNORE INTO `userT` (`id`, `name`, `password`, `email`, `birthday`, `money`, `avatar`) VALUES
(1, '张三', '14e1b600b1fd579f47433b88e8d85291', 'zhangsan@test.com', '1990-01-15 00:00:00', 5000.00, NULL),
(2, '李四', '14e1b600b1fd579f47433b88e8d85291', 'lisi@test.com', '1992-05-20 00:00:00', 3000.00, NULL),
(3, '王五', '14e1b600b1fd579f47433b88e8d85291', 'wangwu@test.com', '1988-11-08 00:00:00', 8000.00, NULL),
(4, '赵六', '14e1b600b1fd579f47433b88e8d85291', 'zhaoliu@test.com', '1995-03-25 00:00:00', 1500.00, NULL),
(5, '孙七', '14e1b600b1fd579f47433b88e8d85291', 'sunqi@test.com', '1993-07-12 00:00:00', 4200.00, NULL);

-- 2. 一般用户信息表 (User) - 用于列表展示
CREATE TABLE IF NOT EXISTS `User` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `date` date NOT NULL,
  `name` varchar(45) NOT NULL,
  `province` varchar(45) DEFAULT NULL,
  `city` varchar(45) DEFAULT NULL,
  `address` varchar(45) DEFAULT NULL,
  `zip` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8;

-- 插入测试用的一般用户数据
INSERT IGNORE INTO `User` (`id`, `date`, `name`, `province`, `city`, `address`, `zip`) VALUES
(1, '2026-01-10', '王小虎', '上海市', '上海市', '浦东新区南京东路100号', '200001'),
(2, '2026-01-15', '张小明', '北京市', '北京市', '朝阳区建国路200号', '100022'),
(3, '2026-02-01', '刘小华', '广东省', '广州市', '番禺区天河路300号', '510000'),
(4, '2026-02-10', '李小强', '广东省', '深圳市', '南山区深南大道400号', '518000'),
(5, '2026-02-20', '赵小光', '浙江省', '杭州市', '西湖区文三路500号', '310000'),
(6, '2026-03-01', '周小东', '江苏省', '南京市', '玄武区中山路600号', '210000'),
(7, '2026-03-05', '吴小西', '四川省', '成都市', '武侯区人民路700号', '610000'),
(8, '2026-03-10', '郑小南', '湖北省', '武汉市', '武昌区东湖路800号', '430000'),
(9, '2026-03-15', '陈小北', '山东省', '济南市', '历下区泉城路900号', '250000'),
(10, '2026-03-20', '杨小中', '河南省', '郑州市', '金水区花园路1000号', '450000'),
(11, '2026-04-01', '黄小文', '福建省', '福州市', '鼓楼区五四路1100号', '350000'),
(12, '2026-04-05', '林小武', '湖南省', '长沙市', '岳麓区麓山路1200号', '410000'),
(13, '2026-04-10', '何小军', '安徽省', '合肥市', '包河区长江路1300号', '230000'),
(14, '2026-04-15', '马小飞', '辽宁省', '沈阳市', '和平区中华路1400号', '110000'),
(15, '2026-04-20', '罗小云', '陕西省', '西安市', '雁塔区长安路1500号', '710000'),
(16, '2026-05-01', '梁小明', '重庆市', '重庆市', '渝中区解放路1600号', '400000'),
(17, '2026-05-05', '宋小华', '天津市', '天津市', '和平区南京路1700号', '300000'),
(18, '2026-05-10', '唐小磊', '河北省', '石家庄市', '长安区中山路1800号', '050000'),
(19, '2026-05-15', '韩小婷', '山西省', '太原市', '迎泽区五一路1900号', '030000'),
(20, '2026-05-20', '冯小龙', '吉林省', '长春市', '南关区人民大街2000号', '130000');

-- 3. 文章表 (article) - 用于文章管理
CREATE TABLE IF NOT EXISTS `article` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `title` varchar(200) NOT NULL,
  `author` varchar(50) DEFAULT NULL,
  `category` varchar(50) DEFAULT NULL,
  `date` date DEFAULT NULL,
  `status` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- 插入测试文章数据
INSERT IGNORE INTO `article` (`id`, `title`, `author`, `category`, `date`, `status`) VALUES
(1, 'Vue 3 入门教程', '张三', '技术', '2026-05-10', '已发布'),
(2, 'Element Plus 使用指南', '李四', '技术', '2026-05-12', '已发布'),
(3, '响应式布局实践', '王五', '学习', '2026-05-14', '草稿'),
(4, 'CSS 变量主题切换', '张三', '技术', '2026-05-16', '已发布'),
(5, 'Vue Router 路由配置', '李四', '技术', '2026-05-18', '已发布'),
(6, 'Node.js 后端开发', '王五', '技术', '2026-05-20', '草稿'),
(7, 'Spring Boot 实战', '张三', '学习', '2026-05-22', '已发布'),
(8, 'MySQL 数据库设计', '李四', '学习', '2026-05-24', '已发布'),
(9, '前端性能优化', '王五', '技术', '2026-05-26', '草稿'),
(10, '项目部署指南', '张三', '新闻', '2026-05-28', '已发布'),
(11, '团队协作工具', '李四', '生活', '2026-05-30', '已发布'),
(12, '代码审查规范', '王五', '学习', '2026-06-01', '草稿');
