package com.jerry.mekaf.common.util;

import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.common.Mekanism;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.IntPredicate;

/**
 * 工厂按化学品种类合并输入。ChemicalStack 的相等性包含数量，不能用作分组键。
 */
public final class ChemicalDistribution {

    private ChemicalDistribution() {}

    public record Batch(long amount, IntPredicate acceptsOutput) {}

    public static <C extends Chemical<C>, S extends ChemicalStack<C>> void distribute(List<? extends IChemicalTank<C, S>> tanks,
                                                                                      IntPredicate available, BiFunction<Integer, S, @Nullable Batch> lookup) {
        Map<C, List<Integer>> groups = new LinkedHashMap<>();
        List<Integer> empty = new ArrayList<>();
        for (int i = 0; i < tanks.size(); i++) {
            IChemicalTank<C, S> tank = tanks.get(i);
            if (!tank.isEmpty()) {
                groups.computeIfAbsent(tank.getType(), key -> new ArrayList<>()).add(i);
            } else if (available.test(i)) {
                empty.add(i);
            }
        }
        for (List<Integer> processes : groups.values()) {
            if (processes.size() == 1 && empty.isEmpty()) {
                continue;
            }
            IChemicalTank<C, S> source = tanks.get(processes.get(0));
            S input = source.getStack();
            Batch batch = null;
            for (int process : processes) {
                batch = lookup.apply(process, input);
                if (batch != null) {
                    break;
                }
            }
            if (batch == null) {
                continue;
            }
            if (batch.amount() <= 0) {
                Mekanism.logger.error("Cannot distribute {} with non-positive recipe input amount {}", input, batch.amount());
                continue;
            }
            // 已有原料的工序也可能因切换配方而被旧产物堵住，保留其原量，不再向其中分配。
            processes.removeIf(batch.acceptsOutput().negate()::test);
            if (processes.isEmpty()) {
                continue;
            }
            long total = 0;
            for (int process : processes) {
                total += tanks.get(process).getStored();
            }
            long maxProcesses = total / batch.amount();
            for (Iterator<Integer> iterator = empty.iterator(); processes.size() < maxProcesses && iterator.hasNext();) {
                int target = iterator.next();
                if (batch.acceptsOutput().test(target)) {
                    processes.add(target);
                    iterator.remove();
                }
            }
            int count = processes.size();
            if (count == 1) {
                continue;
            }
            // 各工序先平分完整批次，剩余批次和不足一批的尾数依次分配，并受单罐容量限制。
            long perTank = total / count / batch.amount() * batch.amount();
            long remainder = total - perTank * count;
            long extra = Math.min(batch.amount(), source.getCapacity() - perTank);
            for (int process : processes) {
                IChemicalTank<C, S> tank = tanks.get(process);
                long amount = perTank + Math.min(extra, remainder);
                remainder -= amount - perTank;
                if (amount == 0) {
                    tank.setEmpty();
                } else if (tank.getStored() != amount) {
                    tank.setStackUnchecked(tank.createStack(input, amount));
                }
            }
        }
    }
}
