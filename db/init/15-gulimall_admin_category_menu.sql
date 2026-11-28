USE gulimall_admin;

START TRANSACTION;

INSERT INTO sys_menu (parent_id, name, type, icon, order_num)
SELECT 0, '商品系统', 0, 'editor', 1
WHERE NOT EXISTS (
    SELECT 1 FROM sys_menu
    WHERE parent_id = 0 AND name = '商品系统' AND type = 0
);

SET @product_menu_id = (
    SELECT MIN(menu_id) FROM sys_menu
    WHERE parent_id = 0 AND name = '商品系统' AND type = 0
);

INSERT INTO sys_menu (parent_id, name, url, type, icon, order_num)
SELECT @product_menu_id, '分类维护', 'product/category', 1, 'menu', 0
WHERE NOT EXISTS (
    SELECT 1 FROM sys_menu
    WHERE parent_id = @product_menu_id AND url = 'product/category' AND type = 1
);

COMMIT;
