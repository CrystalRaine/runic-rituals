package net.runicrituals.logic.runes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.runicrituals.RunicRituals;
import net.runicrituals.logic.runes.action.ActionRune;
import net.runicrituals.logic.runes.element.ElementRune;
import net.runicrituals.logic.runes.enums.CastTrigger;
import net.runicrituals.logic.runes.form.FormRune;
import net.runicrituals.logic.runes.modifier.ModifierRune;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CastingBlock implements Cloneable{

    private List<ModifierRune> modifierRunes = new ArrayList<>();
    private FormRune form;
    private final List<ActionNode> actions = new ArrayList<>();
    public double intensity = 0;
    public boolean pulse = false;
    String boundEntity;
    ItemStack regulatingItem;

    public FormRune getForm() {
        return form;
    }

    private void resetIntensity() {
        intensity = RuneSequence.BASE_INTENSITY;
    }

    public int runeCount() {
        if(isUncastable()) return 0;
        int count = 0;

        count += (form == null ? 0 : 1); // form exists
        count += modifierRunes.size();   // modifier count

        for(ActionNode action : actions) { // count up actions and elements
            count += action.count();
        }

        return count;
    }

    public RuneSequence.CastingBlockTrigger resolveModifiers() {

        while(!modifierRunes.isEmpty()) {
            ModifierRune modifierRune = modifierRunes.removeFirst();
            CastTrigger triggerType = modifierRune.preformModification(this, true);
            if(triggerType != null) {
                if(triggerType == CastTrigger.KILL_EXECUTION) {
                    return new RuneSequence.CastingBlockTrigger(CastTrigger.KILL_EXECUTION, null, null, 0, null);
                } else {
                    return new RuneSequence.CastingBlockTrigger(triggerType, modifierRune.runeslateEntity.getBlockPos(), form.getPosition(), this.toString().hashCode(), this);
                }
            }
        }
        return null;
    }

    @Override
    public CastingBlock clone() {
        try {
            CastingBlock clone = (CastingBlock) super.clone();

            clone.modifierRunes = new ArrayList<>(modifierRunes); // modifierRunes are same object, but list is not.
            clone.form = form.clone();

            // cursorPos, targets, and intensity shouldn't be necessary.
            // setting intensity & cursorPos anyway, since they are non-final, but the other is final sooo.
            clone.intensity = intensity;
            return clone;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }

    public void setLocation(Vec3 ritualPosition) {
        form.setPosition(ritualPosition);
    }

    private static class ActionNode {
        private ActionRune action;
        private final List<ElementRune> elements = new ArrayList<>();

        public int count() {
            int count = 0;
            count += action == null ? 0 : 1;
            count += elements.size();
            return count;
        }
    }

    public CastingBlock(FormRune form) {
        this.form = form;
    }

    public void setModifierRunes(List<ModifierRune> modifierRunes) {
        this.modifierRunes = modifierRunes;
    }

    public double proposeManaCost(Level level) {
        return 0;
    }

    public void cast(Level level) {

        resetIntensity();

        // use reversed lists to keep consistent-clockwise order
        for(ActionNode actionNode : actions.reversed()) {
            for(ElementRune element : actionNode.elements.reversed()) {

                if(!level.isClientSide()) {
                    for (int i = 0; i < intensity; i++) {
                        BlockPos targetBlock = form.getBlockTarget();
                        if (targetBlock != null) {
                            element.applyActionOnBlock(level, form, targetBlock, actionNode.action, this);
                        }
                    }
                } else {
//                    this does not mess up the bijection since it's only client side, vs server side for action usages
                    BlockPos targetBlock = form.getBlockTarget();
                    if (targetBlock != null) {
                        element.createParticle(level, targetBlock, actionNode.action);
                    }
                }

                element.applyActionOnVolume(level, form, actionNode.action, this);
                intensity = element.updateIntensity(actionNode.action, intensity);
                List<Entity> selectedEntities = form.getTargetEntities();

                if(!level.isClientSide() || element.canRunClientSide()) {
                    for (Entity e : selectedEntities) {
                        element.applyActionOnEntity(level, e, actionNode.action, this);
                    }
                }
            }
        }
    }

    public void addAction(ActionRune action) {
        ActionNode actionNode = new ActionNode();
        actionNode.action = action;
        actions.add(actionNode);
    }

    public void addElement(ElementRune e) {
        if(actions.isEmpty()) return;

        actions.getLast().elements.add(e);
    }

    public String formName() {
        if(form != null) {
            return form.toString();
        } else {
            return "";
        }
    }

    @Override
    public String toString() {
        StringBuilder s = new StringBuilder();

        for(ModifierRune m : modifierRunes) {
            s.append(m.toString()).append(" ");
        }

        s.append("| ").append(formName()).append(": ");
        for(ActionNode an : actions.reversed()) {
            s.append(an.action.toString()).append(" [ ");
            for(ElementRune e : an.elements.reversed()) {
                s.append(e.toString()).append(" ");
            }
            s.append("]");
        }

        return s.toString();

    }
    
    public void setBoundEntity(Entity e) {
        if(e == null) {
            boundEntity = null;
        } else {
            boundEntity = e.getStringUUID();
        }
    }
    
    public Entity getBoundEntity() {
        if(boundEntity == null) return null;
        if(form == null) return null;
        if(form.runeslateEntity == null) return null;
        if(form.runeslateEntity.getLevel() == null) return null;
        return form.runeslateEntity.getLevel().getEntity(UUID.fromString(boundEntity));
    }
    
    public void setRegulatingItem(ItemStack itemStack) {
        this.regulatingItem = itemStack;
    }
    
    public ItemStack getRegulatingItem() {
        return regulatingItem;
    }

    public boolean isUncastable() {
        return form == null || actions.isEmpty() || actions.getFirst().elements.isEmpty();
    }
}
