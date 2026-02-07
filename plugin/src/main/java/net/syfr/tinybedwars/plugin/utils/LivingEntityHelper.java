package net.syfr.tinybedwars.plugin.utils;

import org.bukkit.entity.LivingEntity;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class LivingEntityHelper {

    private static final NMSHelper helper;

    private static Field gsa;
    private static Field goalSelector;
    private static Field targetSelector;

    static {
        helper = new NMSHelper();

        try {
            gsa = helper.getClass("net.minecraft.server.%version%.PathfinderGoalSelector")
                    .getDeclaredField("b");
            gsa.setAccessible(true);

            goalSelector = helper.getClass("net.minecraft.server.%version%.EntityInsentient")
                    .getDeclaredField("goalSelector");
            goalSelector.setAccessible(true);

            targetSelector = helper.getClass("net.minecraft.server.%version%.EntityInsentient")
                    .getDeclaredField("targetSelector");
            targetSelector.setAccessible(true);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public static void removePathfinder(LivingEntity entity) {
        try {
            Method methodGetHandle = entity.getClass().getDeclaredMethod("getHandle");
            Object nmsEntity = methodGetHandle.invoke(entity);

            Object goal = goalSelector.get(nmsEntity);
            Object target = targetSelector.get(nmsEntity);

            gsa.set(goal, helper.getClass("org.bukkit.craftbukkit.%version%.util.UnsafeList").newInstance());
            gsa.set(target, helper.getClass("org.bukkit.craftbukkit.%version%.util.UnsafeList").newInstance());

            Method methodA = goal.getClass().getDeclaredMethod("a",
                    int.class,
                    helper.getClass("net.minecraft.server.%version%.PathfinderGoal"));

            methodA.invoke(goal, 0, helper.getClass("net.minecraft.server.%version%.PathfinderGoalFloat")
                    .getConstructor(helper.getClass("net.minecraft.server.%version%.EntityInsentient"))
                    .newInstance(nmsEntity));
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

}
