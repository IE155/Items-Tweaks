package io.qzz.iie.events.combat;

/**
 * 剑格挡功能
 * 使用Minecraft 1.21.5+的minecraft:blocks_attacks数据组件
 * 让所有剑都可以像盾牌一样格挡，减免50%伤害
 */
public class SwordBlocking {

    public static void registerEvents() {
        // 格挡由 SwordBlockingMixin 的组件注入实现，无需额外全局右键回调。
    }
}
