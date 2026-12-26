package com.questboard.quest;

import net.minecraft.nbt.NbtCompound;

import java.util.Random;
import java.util.UUID;

public class QuestInstance {
    public UUID instanceId;
    public String questId;
    public QuestCategory category;
    public QuestRank rank;
    public String dynamicCipherWord = "";
    public String dynamicPlainWord = "";
    public int dynamicShift = 0;
    public float tiltDegrees = 0.0f;

    public QuestInstance() {
        this.instanceId = UUID.randomUUID();
        this.questId = "";
        this.category = QuestCategory.SLAY;
        this.rank = QuestRank.D;
    }

    public static QuestInstance createFrom(QuestDefinition def, Random rng, float tilt) {
        QuestInstance inst = new QuestInstance();
        inst.instanceId = UUID.randomUUID();
        inst.questId = def.id;
        inst.category = def.getCategoryEnum();
        inst.rank = def.getRankEnum();
        inst.tiltDegrees = tilt;

        if (def.riddle != null && "DYNAMIC_CAESAR".equalsIgnoreCase(def.riddle.type)) {
            String plain = (def.riddle.wordPool != null && !def.riddle.wordPool.isEmpty())
                    ? def.riddle.wordPool.get(rng.nextInt(def.riddle.wordPool.size())).toUpperCase()
                    : "IRON";
            int minS = Math.max(1, def.riddle.minShift);
            int maxS = Math.max(minS, def.riddle.maxShift);
            int shift = minS + rng.nextInt(maxS - minS + 1);
            inst.dynamicPlainWord = plain;
            inst.dynamicShift = shift;
            inst.dynamicCipherWord = applyCaesar(plain, shift);
        }
        return inst;
    }

    public static String applyCaesar(String word, int shift) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < word.length(); i++) {
            char c = Character.toUpperCase(word.charAt(i));
            if (c >= 'A' && c <= 'Z') {
                sb.append((char) ('A' + (c - 'A' + shift + 26) % 26));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putUuid("instanceId", instanceId);
        nbt.putString("questId", questId);
        nbt.putString("category", category.name());
        nbt.putString("rank", rank.name());
        nbt.putString("cipher", dynamicCipherWord);
        nbt.putString("plain", dynamicPlainWord);
        nbt.putInt("shift", dynamicShift);
        nbt.putFloat("tilt", tiltDegrees);
        return nbt;
    }

    public static QuestInstance fromNbt(NbtCompound nbt) {
        QuestInstance inst = new QuestInstance();
        inst.instanceId = nbt.containsUuid("instanceId") ? nbt.getUuid("instanceId") : UUID.randomUUID();
        inst.questId = nbt.getString("questId");
        inst.category = QuestCategory.fromString(nbt.getString("category"));
        inst.rank = QuestRank.fromString(nbt.getString("rank"));
        inst.dynamicCipherWord = nbt.getString("cipher");
        inst.dynamicPlainWord = nbt.getString("plain");
        inst.dynamicShift = nbt.getInt("shift");
        inst.tiltDegrees = nbt.getFloat("tilt");
        return inst;
    }
}
