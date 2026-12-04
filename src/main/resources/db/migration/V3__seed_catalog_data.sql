-- Curated e-commerce seed dataset covering commuter headphones, wide-foot running shoes (888/999), appliances, commute outfits, and skincare
INSERT INTO categories (category_code, name, sort_order) VALUES
('headphones', '蓝牙与运动耳机', 1),
('running_shoes', '专业跑步鞋', 2),
('appliances', '品质厨房小电', 3),
('apparel', '都市通勤服饰', 4),
('skincare', '敏感肌修护护肤', 5);

-- 1. Headphones
INSERT INTO products (product_id, category_code, title, brand, model_name, shop_name, status, min_price, cover_image, summary, attributes_json, tags_json) VALUES
(101, 'headphones', '声阔 AeroFit 开放式不入耳通勤蓝牙耳机', 'Soundcore声阔', 'AeroFit', '声阔官方旗舰店', 'ON_SALE', 399.00, '/images/products/p_101.svg',
 '气传导开放式耳挂设计，稳固不掉、久戴不胀耳；标准版可记录多台配对设备但同一时刻只能连接一台，Pro版支持双设备同时连接。',
 '{"wearing_type":"open_ear","scene":"commute,running","stability":"ear_hook_high","multi_device":"record_multi_connect_one","waterproof":"IPX7"}',
 '["开放式不入耳","稳固防掉","通勤舒适","IPX7防水"]'),

(102, 'headphones', '漫步者 Comfo Run 骨传导运动通勤耳机', 'EDIFIER漫步者', 'Comfo Run', '漫步者官方旗舰店', 'ON_SALE', 369.00, '/images/products/p_102.svg',
 '液态硅胶包裹记忆钛丝骨架，跑步颠簸不脱落，开放双耳兼顾地铁与街道环境音安全，17小时长续航。',
 '{"wearing_type":"bone_conduction","scene":"commute,running","stability":"neckband_high","multi_device":"connect_one","waterproof":"IP55"}',
 '["骨传导不入耳","跑步不掉","17h续航","安全环境音"]'),

(103, 'headphones', '索尼 WH-CH520 轻量头戴式无线蓝牙耳机', 'Sony索尼', 'WH-CH520', '索尼官方旗舰店', 'ON_SALE', 349.00, '/images/products/p_103.svg',
 '仅147g超轻量化压耳式头戴设计，支持50小时超长续航与双设备同时连接切换，适合日常地铁通勤与办公学习。',
 '{"wearing_type":"over_ear","scene":"commute,office","stability":"headband_medium","multi_device":"multipoint_two","weight_g":"147"}',
 '["头戴式不入耳","147g超轻","50h续航","双设备同连"]'),

(104, 'headphones', '华为 FreeBuds 6i 智慧动态降噪入耳式耳机', 'HUAWEI华为', 'FreeBuds 6i', '华为官方旗舰店', 'ON_SALE', 499.00, '/images/products/p_104.svg',
 '旗舰级三麦克风深度主动降噪，贴合耳道入耳式硅胶耳塞设计，地铁降噪表现出色。',
 '{"wearing_type":"in_ear","scene":"commute,subway","stability":"in_ear_medium","multi_device":"multipoint_two","anc":"deep_anc"}',
 '["入耳式","深度降噪","双设备连接","快充长续航"]'),

(105, 'headphones', '索尼 WH-1000XM5 旗舰头戴式无线降噪耳机', 'Sony索尼', 'WH-1000XM5', '索尼官方旗舰店', 'ON_SALE', 1999.00, '/images/products/p_105.svg',
 '双芯驱动8麦克风旗舰主动降噪，柔软减压皮革耳罩，适合差旅飞行与静谧办公。',
 '{"wearing_type":"over_ear","scene":"commute,travel,office","stability":"headband_medium","multi_device":"multipoint_two","anc":"flagship_anc"}',
 '["旗舰降噪","头戴包耳","双设备连接","高解析音质"]');

-- 2. Running Shoes (888 & 999 directly match architecture & interview examples)
INSERT INTO products (product_id, category_code, title, brand, model_name, shop_name, status, min_price, cover_image, summary, attributes_json, tags_json) VALUES
(888, 'running_shoes', '耐克 Air Zoom Pegasus 41 飞马男子日常慢跑鞋', 'Nike耐克', 'Pegasus 41', '耐克官方旗舰店', 'ON_SALE', 699.00, '/images/products/p_888.svg',
 'ReactX泡绵搭配前后掌双Zoom Air气垫，采用D楦标准宽度鞋楦，包裹紧凑，适合标准脚型日常5-10公里慢跑训练，重度宽脚可能前掌偏紧。',
 '{"foot_width_fit":"standard_d","running_scene":"daily_jogging","cushioning":"zoom_air","pronation":"neutral","weight_g":"297"}',
 '["飞马41","D楦标准宽","双气垫回弹","日常慢跑"]'),

(999, 'running_shoes', '耐克 Structure 25 宽楦稳定支撑男子跑鞋', 'Nike耐克', 'Structure 25 Wide', '耐克官方旗舰店', 'ON_SALE', 749.00, '/images/products/p_999.svg',
 '专为宽脚与足弓外翻跑者打造，采用2E加宽前掌鞋楦与中足稳定支撑系统，高脚背与宽前掌穿着不挤脚，兼顾日常通勤健步与长距离慢跑。',
 '{"foot_width_fit":"wide_2e","running_scene":"daily_jogging,stability","cushioning":"cushlon_3_zoom","pronation":"stability_support","weight_g":"315"}',
 '["2E加宽鞋楦","宽脚友好","足弓稳定支撑","通勤慢跑"]'),

(890, 'running_shoes', '亚瑟士 GEL-KAYANO 31 2E宽楦旗舰支撑跑鞋', 'ASICS亚瑟士', 'GEL-KAYANO 31 2E', '亚瑟士官方旗舰店', 'ON_SALE', 999.00, '/images/products/p_890.svg',
 '4D引导系统配合PureGEL后跟缓震胶，2E宽楦充足前掌空间，适合大体重及宽脚跑者长距离保护。',
 '{"foot_width_fit":"wide_2e","running_scene":"long_distance,stability","cushioning":"pure_gel_ffblast","pronation":"max_stability","weight_g":"305"}',
 '["2E宽楦","旗舰支撑","大体重保护","PureGEL缓震"]'),

(891, 'running_shoes', '耐克 Vaporfly 3 全掌碳板马拉松竞速跑鞋', 'Nike耐克', 'Vaporfly 3', '耐克官方旗舰店', 'ON_SALE', 1599.00, '/images/products/p_891.svg',
 'ZoomX超临界泡绵搭配全掌Flyplate碳纤维板，专为短距离竞速与精英全马比赛设计；鞋楦偏窄且对小腿力量要求高，不适合日常休闲慢跑或宽脚初跑者。',
 '{"foot_width_fit":"narrow_race","running_scene":"short_race,marathon_elite","cushioning":"zoomx_carbon","pronation":"neutral_elite","weight_g":"198"}',
 '["全掌碳板","198g超轻竞速","精英比赛款","窄楦包裹"]'),

(892, 'running_shoes', '耐克 Winflo 9 旧季停产轻量慢跑鞋', 'Nike耐克', 'Winflo 9', '耐克官方旗舰店', 'OFF_SHELF', 399.00, '/images/products/p_892.svg',
 '旧季清仓款式，当前已停产下架。',
 '{"foot_width_fit":"standard_d","running_scene":"daily_jogging","cushioning":"air","pronation":"neutral","weight_g":"285"}',
 '["旧款已下架"]');

-- 3. Kitchen Appliances
INSERT INTO products (product_id, category_code, title, brand, model_name, shop_name, status, min_price, cover_image, summary, attributes_json, tags_json) VALUES
(301, 'appliances', '美的 MB-FB40 立体IH电磁加热柴火饭电饭煲 4L', 'Midea美的', 'MB-FB40', '美的官方旗舰店', 'ON_SALE', 399.00, '/images/products/p_301.svg',
 '1300W大火力立体IH电磁环绕加热，精铁釜内胆受热均匀，支持22分钟快速热水饭，适合3-6口家庭。',
 '{"heating_type":"ih","capacity_l":"4.0","liner":"iron_nonstick","household_size":"3-6"}',
 '["立体IH加热","4L家用","22分钟快煮","柴火饭香"]'),

(302, 'appliances', '苏泊尔 SF40HC 远红外本釜 0涂层不锈钢电饭煲 4L', 'SUPOR苏泊尔', 'SF40HC', '苏泊尔官方旗舰店', 'ON_SALE', 499.00, '/images/products/p_302.svg',
 '316L医用级0涂层水润膜不锈钢球釜内胆，耐磨不挑钢丝球，顶部远红外穿透加热搭配底部IH。',
 '{"heating_type":"ih_infrared","capacity_l":"4.0","liner":"zero_coating_316l","household_size":"3-6"}',
 '["0涂层316L","远红外+IH","球釜厚胆","健康易洗"]'),

(303, 'appliances', '米家 智能迷你小饭煲 1.6L 一人食专享', 'MIJIA米家', 'MDFBZ02ACM', '小米官方旗舰店', 'ON_SALE', 169.00, '/images/products/p_303.svg',
 '小巧不占地，支持手机APP远程预约保温与营养食谱，适合单身独居或情侣小饭量。',
 '{"heating_type":"plate","capacity_l":"1.6","liner":"nonstick","household_size":"1-2"}',
 '["1.6L迷你","一人食","APP预约","高性价比"]');

-- 4. Commute Apparel
INSERT INTO products (product_id, category_code, title, brand, model_name, shop_name, status, min_price, cover_image, summary, attributes_json, tags_json) VALUES
(401, 'apparel', '优衣库 AirSense 轻量弹力免烫通勤西装外套', 'UNIQLO优衣库', 'AirSense Jacket', '优衣库官方旗舰店', 'ON_SALE', 399.00, '/images/products/p_401.svg',
 '高弹速干轻量面料，机洗不易起皱，久坐办公无束缚，轻松搭配通勤休闲裤。',
 '{"garment_part":"top","style":"commute_smart","season":"spring_autumn","washable":"machine_wash"}',
 '["轻量免烫","通勤上装","弹力舒适","可机洗"]'),

(402, 'apparel', '优衣库 垂感抗皱空气感修身通勤九分长裤', 'UNIQLO优衣库', 'AirSense Pants', '优衣库官方旗舰店', 'ON_SALE', 249.00, '/images/products/p_402.svg',
 '利落锥形剪裁修饰腿型，腰部隐藏松紧设计，与AirSense外套同色成套穿搭或单穿皆宜。',
 '{"garment_part":"bottom","style":"commute_smart","season":"all_season","washable":"machine_wash"}',
 '["垂感抗皱","通勤下装","成套穿搭","隐藏松紧腰"]');

-- 5. Skincare
INSERT INTO products (product_id, category_code, title, brand, model_name, shop_name, status, min_price, cover_image, summary, attributes_json, tags_json) VALUES
(501, 'skincare', '理肤泉 新B5多效修护霜 泛醇积雪草舒缓泛红', 'La Roche-Posay理肤泉', 'Cicaplast B5+', '理肤泉官方旗舰店', 'ON_SALE', 139.00, '/images/products/p_501.svg',
 '5%高浓度维生素原B5协同羟基积雪草苷，针对换季突发泛红、刷酸后屏障受损急救厚敷；油皮日常建议薄涂乳化。',
 '{"skin_type":"sensitive,barrier_repair","texture":"rich_balm","alcohol_free":"true","key_ingredient":"panthenol_5_madecassoside"}',
 '["5%泛醇B5","急救修护","无酒精","褪红舒缓"]'),

(502, 'skincare', '珂润 润浸保湿滋养乳霜 神经酰胺敏感肌面霜', 'Curel珂润', 'Intensive Moisture Cream', '珂润官方旗舰店', 'ON_SALE', 158.00, '/images/products/p_502.svg',
 '添加蓝桉叶提取物与神经酰胺功能物质，冰淇淋轻盈空气质地好吸收不闷痘，适合干敏与混油敏日常早晚保湿维稳。',
 '{"skin_type":"dry_sensitive,combo_sensitive","texture":"light_cream","alcohol_free":"true","key_ingredient":"ceramide"}',
 '["神经酰胺","轻盈不闷","无香料无酒精","日常维稳"]');

-- Sellable SKUs
INSERT INTO product_skus (sku_id, product_id, sku_name, color, size_spec, price, stock, status) VALUES
-- 101 AeroFit (note two black specs: 标准版 399 vs Pro双连版 599 -> tests SKU disambiguation & price ceiling!)
('SKU_101_BLK_STD', 101, '声阔 AeroFit 曜石黑 标准版', '黑色', '标准版', 399.00, 35, 'ACTIVE'),
('SKU_101_WHT_STD', 101, '声阔 AeroFit 云母白 标准版', '白色', '标准版', 399.00, 20, 'ACTIVE'),
('SKU_101_BLK_PRO', 101, '声阔 AeroFit 曜石黑 Pro双连版', '黑色', 'Pro双连版', 599.00, 15, 'ACTIVE'),

-- 102 Comfo Run
('SKU_102_BLK_STD', 102, '漫步者 Comfo Run 玄黑 标准版', '黑色', '标准版', 369.00, 40, 'ACTIVE'),
('SKU_102_ORG_STD', 102, '漫步者 Comfo Run 活力橙 标准版', '橙色', '标准版', 369.00, 18, 'ACTIVE'),

-- 103 Sony WH-CH520
('SKU_103_BLK_STD', 103, '索尼 WH-CH520 黑色 标准版', '黑色', '标准版', 349.00, 25, 'ACTIVE'),
('SKU_103_BEG_STD', 103, '索尼 WH-CH520 米色 标准版', '米色', '标准版', 349.00, 22, 'ACTIVE'),

-- 104 Huawei FreeBuds 6i (in_ear)
('SKU_104_BLK_STD', 104, '华为 FreeBuds 6i 幻夜黑 标准版', '黑色', '标准版', 499.00, 50, 'ACTIVE'),
('SKU_104_PUR_STD', 104, '华为 FreeBuds 6i 流光紫 标准版', '紫色', '标准版', 499.00, 30, 'ACTIVE'),

-- 105 Sony XM5 (> 500 RMB)
('SKU_105_BLK_STD', 105, '索尼 WH-1000XM5 黑色 标准版', '黑色', '标准版', 1999.00, 12, 'ACTIVE'),

-- 888 Nike Pegasus 41
('SKU_888_BLK_40', 888, '耐克 飞马41 黑色 40码', '黑色', '40码', 699.00, 10, 'ACTIVE'),
('SKU_888_BLK_42', 888, '耐克 飞马41 黑色 42码', '黑色', '42码', 699.00, 15, 'ACTIVE'),
('SKU_888_WHT_42', 888, '耐克 飞马41 白绿 42码', '白色', '42码', 699.00, 12, 'ACTIVE'),

-- 999 Nike Structure 25 Wide 2E
('SKU_999_BLK_40', 999, '耐克 Structure 25 宽楦 黑色 40码', '黑色', '40码', 749.00, 8, 'ACTIVE'),
('SKU_999_BLK_42', 999, '耐克 Structure 25 宽楦 黑色 42码', '黑色', '42码', 749.00, 16, 'ACTIVE'),
('SKU_999_GRY_42', 999, '耐克 Structure 25 宽楦 灰白 42码', '灰白', '42码', 749.00, 14, 'ACTIVE'),
('SKU_999_BLK_43', 999, '耐克 Structure 25 宽楦 黑色 43码', '黑色', '43码', 749.00, 0, 'ACTIVE'),

-- 890 ASICS Kayano 31 2E
('SKU_890_BLK_40', 890, '亚瑟士 Kayano 31 2E宽楦 黑色 40码', '黑色', '40码', 999.00, 9, 'ACTIVE'),
('SKU_890_BLK_42', 890, '亚瑟士 Kayano 31 2E宽楦 黑色 42码', '黑色', '42码', 999.00, 11, 'ACTIVE'),

-- 891 Nike Vaporfly 3
('SKU_891_RED_42', 891, '耐克 Vaporfly 3 竞速红 42码', '红色', '42码', 1599.00, 6, 'ACTIVE'),

-- 892 Off-shelf shoe
('SKU_892_BLK_42', 892, '耐克 Winflo 9 黑色 42码', '黑色', '42码', 399.00, 0, 'DISABLED'),

-- 301, 302, 303 Appliances
('SKU_301_TIT_4L', 301, '美的 MB-FB40 钛金灰 4L标准装', '钛金灰', '4L标准装', 399.00, 20, 'ACTIVE'),
('SKU_302_SLV_4L', 302, '苏泊尔 SF40HC 星耀银 4L无涂层装', '星耀银', '4L无涂层装', 499.00, 15, 'ACTIVE'),
('SKU_303_WHT_16L', 303, '米家 迷你饭煲 纯白 1.6L标准装', '白色', '1.6L标准装', 169.00, 30, 'ACTIVE'),

-- 401, 402 Apparel
('SKU_401_NVY_L', 401, '优衣库 AirSense西装 藏青色 L码', '藏青色', 'L码', 399.00, 20, 'ACTIVE'),
('SKU_401_GRY_XL', 401, '优衣库 AirSense西装 深灰色 XL码', '深灰色', 'XL码', 399.00, 15, 'ACTIVE'),
('SKU_402_NVY_L', 402, '优衣库 通勤九分裤 藏青色 L码', '藏青色', 'L码', 249.00, 25, 'ACTIVE'),
('SKU_402_KHK_L', 402, '优衣库 通勤九分裤 卡其色 L码', '卡其色', 'L码', 249.00, 18, 'ACTIVE'),

-- 501, 502 Skincare
('SKU_501_STD_40ML', 501, '理肤泉 新B5修护霜 白色 40ml', '白色', '40ml', 139.00, 30, 'ACTIVE'),
('SKU_501_MAX_100ML', 501, '理肤泉 新B5修护霜 白色 100ml', '白色', '100ml', 219.00, 20, 'ACTIVE'),
('SKU_502_STD_40G', 502, '珂润 保湿滋养乳霜 蓝白 40g', '蓝白', '40g', 158.00, 28, 'ACTIVE');
