// Near Infinity - An Infinity Engine Browser and Editor
// Copyright (C) 2001 Jon Olav Hauglid
// See LICENSE.txt for license information

package org.infinity.resource.cre.editor;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

import org.infinity.resource.Profile;
import org.infinity.resource.cre.decoder.util.AnimationInfo;

/**
 * Describes which game profiles and creature animation families are handled by the
 * {@link CreatureAnimationEditor}.
 *
 * <p>
 * Animation families are not duplicated here: they are resolved through {@link AnimationInfo.Type}, which already
 * knows the animation id ranges valid for each game profile.
 * </p>
 *
 * <h2>Engine facts the editor design relies on</h2>
 * <p>
 * Determined by inspecting the BG:EE, BG2:EE and IWD:EE 2.7.3.0 executables together with their symbols, and checked
 * against resource names found in the installed games. The code cited below was compared across the three builds
 * and is identical, apart from the placement of compiler-generated jump tables. Class and method names are the
 * engine's own symbol names.
 * </p>
 * <ul>
 * <li>{@code CGameAnimationType::SetAnimationType} selects the engine class from the animation id alone, using fixed
 * code. {@code 0x2###} maps to {@code MonsterLayeredSpell}, {@code 0x8###} to {@code MonsterLayered} and {@code 0xE###}
 * to {@code MonsterIcewind}. Ids in {@code 0x7###} map to {@code MonsterOld} for a fixed set of sub-ranges and to
 * {@code Monster} otherwise (see {@link AnimationInfo.Type#MONSTER_OLD} and {@link AnimationInfo.Type#MONSTER}).
 * A new id cannot change which class handles it.</li>
 * <li>Each class reads its attributes from an INI resource in its {@code Unmarshal} method. {@code MonsterLayered}
 * reads {@code resref}, {@code resref_weapon1}, {@code resref_weapon2} and {@code hide_weapons} from
 * {@code [monster_layered]}; {@code MonsterLayeredSpell} reads {@code resref}, {@code resref_weapon1} and
 * {@code resref_weapon2} from {@code [monster_layered_spell]}. For these two families (0x8### and 0x2###) a new
 * animation id can therefore be defined with resources only (an INI plus BAM files).</li>
 * <li>{@code Monster} (0x7###) reads only {@code [general]} and {@code [monster]} ({@code palette1},
 * {@code palette2}), {@code MonsterOld} reads {@code [monster_old]} and {@code MonsterIcewind} (0xE###) reads
 * {@code [general]} and {@code [monster_icewind]}. None of them reads a {@code resref} key, and their constructors
 * contain fixed lists of resource name prefixes. Whether new ids can be defined for these families by resources
 * alone has not been established.</li>
 * <li>Equipment overlays are applied through the virtual {@code EquipWeapon} (called from {@code CItem::Equip} with a
 * code derived from the item header's animation field). {@code EquipShield} and {@code EquipHelmet} are overridden only
 * by {@code Character} and {@code CharacterOld}, so none of the four supported families has a shield or helmet
 * overlay. {@code MonsterOld} has no {@code EquipWeapon} override either.</li>
 * <li>{@code MonsterLayered} and {@code MonsterLayeredSpell} compare the item's animation code with exactly two
 * strings ({@code resref_weapon1}, {@code resref_weapon2}) and build {@code <resref><code>G1}, {@code G1E},
 * {@code G2} and {@code G2E}. At most two weapon codes can be served per id, and no overlay is drawn on a
 * mismatch.</li>
 * <li>{@code Monster} builds {@code <resref>G1<code>} and {@code <resref>G2<code>}, with a code of up to two
 * characters (for example {@code MFIGG1AX}, {@code MKULG1SL}), and has a branch selected by the ability's "is bullet"
 * flag.</li>
 * </ul>
 * <p>
 * Design decision: weapons, shields and dual-wielding are to be provided as complete bodies rendered together, with
 * one animation id per equipment combination, rather than relying on the engine overlays above. Generated resource
 * names must be handled case-insensitively, since the engine's own literals are mixed-case (for example
 * {@code MGo1}).
 * </p>
 */
public final class EditorSupport {
  /** Game profiles supported by the editor. All of them share the Enhanced Edition engine. */
  private static final Set<Profile.Game> SUPPORTED_GAMES = Collections.unmodifiableSet(EnumSet.of(
      Profile.Game.BG1EE, Profile.Game.BG1SoD, Profile.Game.BG2EE, Profile.Game.IWDEE, Profile.Game.EET));

  /**
   * Animation families (0x2###, 0x7###, 0x8###, 0xE###) the editor may handle. The 0x7### ids are split into the
   * two types {@code MONSTER} and {@code MONSTER_OLD} by {@link AnimationInfo.Type}; both are covered.
   */
  private static final Set<AnimationInfo.Type> SUPPORTED_FAMILIES = Collections.unmodifiableSet(EnumSet.of(
      AnimationInfo.Type.MONSTER_LAYERED_SPELL, AnimationInfo.Type.MONSTER, AnimationInfo.Type.MONSTER_OLD,
      AnimationInfo.Type.MONSTER_LAYERED, AnimationInfo.Type.MONSTER_ICEWIND));

  /** Returns the game profiles supported by the editor. */
  public static Set<Profile.Game> getSupportedGames() {
    return SUPPORTED_GAMES;
  }

  /** Returns the animation families supported by the editor. */
  public static Set<AnimationInfo.Type> getSupportedFamilies() {
    return SUPPORTED_FAMILIES;
  }

  /** Returns whether the specified game profile is supported by the editor. */
  public static boolean isGameSupported(Profile.Game game) {
    return game != null && SUPPORTED_GAMES.contains(game);
  }

  /** Returns whether the currently opened game is supported by the editor. */
  public static boolean isGameSupported() {
    return Profile.isGameOpen() && isGameSupported(Profile.getGame());
  }

  /**
   * Returns the animation family of the specified animation id for the given game, or {@code null} if the id is not
   * covered by any family known to {@link AnimationInfo.Type} or if no game is opened.
   */
  public static AnimationInfo.Type getFamily(Profile.Game game, int animationId) {
    if (!Profile.isGameOpen()) {
      return null;
    }
    for (final AnimationInfo.Type type : AnimationInfo.Type.values()) {
      if (type.contains(game, animationId)) {
        return type;
      }
    }
    return null;
  }

  /**
   * Returns whether the specified animation id belongs to an animation family supported by the editor in the given
   * game profile. A game must be opened, since animation ranges depend on the opened game's configuration.
   */
  public static boolean isAnimationSupported(Profile.Game game, int animationId) {
    return Profile.isGameOpen() && isGameSupported(game) && SUPPORTED_FAMILIES.contains(getFamily(game, animationId));
  }

  private EditorSupport() {
  }
}
