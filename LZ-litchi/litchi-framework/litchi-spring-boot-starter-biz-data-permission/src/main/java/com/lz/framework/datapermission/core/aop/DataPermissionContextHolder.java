package com.lz.framework.datapermission.core.aop;

import com.lz.framework.datapermission.core.annotation.DataPermission;
import com.alibaba.ttl.TransmittableThreadLocal;

import java.util.LinkedList;
import java.util.List;

/**
 * {@link DataPermission} 注解的 Context 上下文
 *
 * @author 荔枝源码
 */
public class DataPermissionContextHolder {

    /**
     * 使用 List 的原因，可能存在方法的嵌套调用
     */
    private static final ThreadLocal<LinkedList<DataPermission>> DATA_PERMISSIONS =
            TransmittableThreadLocal.withInitial(LinkedList::new);

    /**
     * 获得当前的 DataPermission 注解
     *
     * @return DataPermission 注解
     */
    public static DataPermission get() {
        return DATA_PERMISSIONS.get().peekLast();
    }

    /**
     * 入栈 DataPermission 注解
     *
     * @param dataPermission DataPermission 注解
     */
    public static void add(DataPermission dataPermission) {
        DATA_PERMISSIONS.get().addLast(dataPermission);
    }

    /**
     * 出栈 DataPermission 注解
     *
     * @return DataPermission 注解；栈为空（嵌套调用已提前出栈）时返回 null，不再抛出 NoSuchElementException
     */
    public static DataPermission remove() {
        LinkedList<DataPermission> permissions = DATA_PERMISSIONS.get();
        DataPermission dataPermission = permissions.pollLast();
        // 无元素时，清空 ThreadLocal
        if (permissions.isEmpty()) {
            DATA_PERMISSIONS.remove();
        }
        return dataPermission;
    }

    /**
     * 出栈指定的 DataPermission 注解
     *
     * <p>嵌套调用时，栈顶不一定是当前方法的注解（可能已被内层提前出栈），
     * 按栈顺序盲目 {@link #remove()} 会误删外层注解，导致外层出栈时栈已为空。
     * 故这里只移除栈中最后一个等于 {@code dataPermission} 的元素，避免误删。
     *
     * @param dataPermission DataPermission 注解
     * @return 是否成功移除
     */
    public static boolean remove(DataPermission dataPermission) {
        LinkedList<DataPermission> permissions = DATA_PERMISSIONS.get();
        boolean result = permissions.removeLastOccurrence(dataPermission);
        // 无元素时，清空 ThreadLocal
        if (permissions.isEmpty()) {
            DATA_PERMISSIONS.remove();
        }
        return result;
    }

    /**
     * 获得所有 DataPermission
     *
     * @return DataPermission 队列
     */
    public static List<DataPermission> getAll() {
        return DATA_PERMISSIONS.get();
    }

    /**
     * 清空上下文
     *
     * 目前仅仅用于单测
     */
    public static void clear() {
        DATA_PERMISSIONS.remove();
    }

}
