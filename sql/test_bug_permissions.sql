-- 测试Bug功能权限配置
-- 注意：这些权限仅用于测试环境，生产环境不应该分配给任何用户

-- 添加测试Bug相关的权限
INSERT INTO SYS_MENU (ID, MENU_NAME, PERMISSION, COMPONENT, ICON, MENU_TYPE, ORDER_NUM, CREATE_BY, CREATE_TIME, UPDATE_BY, UPDATE_TIME)
VALUES
-- 测试Bug管理菜单（父菜单）
(SEQ_SYS_MENU.NEXTVAL, '测试Bug管理', 'test-bug', 'test/TestBug', 'bug', 1, 100, 'admin', SYSDATE, 'admin', SYSDATE);

-- 获取刚插入的菜单ID（假设是最大的ID）
DECLARE
    v_parent_menu_id NUMBER;
BEGIN
    SELECT MAX(ID) INTO v_parent_menu_id FROM SYS_MENU WHERE PERMISSION = 'test-bug';

    -- 插入子权限
    INSERT INTO SYS_MENU (ID, MENU_NAME, PERMISSION, COMPONENT, ICON, MENU_TYPE, ORDER_NUM, CREATE_BY, CREATE_TIME, UPDATE_BY, UPDATE_TIME, PARENT_ID)
    VALUES
    (SEQ_SYS_MENU.NEXTVAL, '触发测试Bug', 'test-bug:trigger', 'test/TestBug', 'bug', 2, 1, 'admin', SYSDATE, 'admin', SYSDATE, v_parent_menu_id);

    INSERT INTO SYS_MENU (ID, MENU_NAME, PERMISSION, COMPONENT, ICON, MENU_TYPE, ORDER_NUM, CREATE_BY, CREATE_TIME, UPDATE_BY, UPDATE_TIME, PARENT_ID)
    VALUES
    (SEQ_SYS_MENU.NEXTVAL, '查看测试Bug统计', 'test-bug:view', 'test/TestBug', 'eye', 2, 2, 'admin', SYSDATE, 'admin', SYSDATE, v_parent_menu_id);

    COMMIT;
    DBMS_OUTPUT.PUT_LINE('测试Bug权限添加成功，父菜单ID: ' || v_parent_menu_id);
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('添加权限失败: ' || SQLERRM);
END;
/

-- 给管理员角色分配权限（可选，根据你的管理员角色ID调整）
-- 假设管理员角色ID为1，如果不同请修改
INSERT INTO SYS_ROLE_MENU (ROLE_ID, MENU_ID)
SELECT 1, ID FROM SYS_MENU WHERE PERMISSION LIKE 'test-bug%';

COMMIT;
DBMS_OUTPUT.PUT_LINE('已给管理员角色分配测试Bug权限');
