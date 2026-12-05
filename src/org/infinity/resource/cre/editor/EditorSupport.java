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
 * Determined by inspecting the game executables (BG:EE, BG2:EE and IWD:EE builds 2.7.3.0, with symbols). The relevant code
 * paths are identical across the three builds. Class and method names below are the engine's own symbol names.
 * </p>
 * <ul>
 * <li>{@code CGameAnimationType::SetAnimationType} selects the engine class from the animation id alone, using fixed
 * code. {@code 0x2###} maps to {@code MonsterLayeredSpell}, {@code 0x8###} to {@code MonsterLayered} and {@code 0xE###}
 * to {@code MonsterIcewind}. Ids in {@code 0x7###} map to {@code MonsterOld} for a fixed set of sub-ranges and to
 * {@code Monster} otherwise (see {@link AnimationInfo.Type#MONSTER_OLD} and {@link AnimationInfo.Type#MONSTER}).
 * New ids therefore cannot change which class handles them.</li>
 * <li>Per-animation attributes are read from an INI resource by {@code &lt;Class&gt;::Unmarshal}. For {@code 0x8###}
 * and {@code 0x2###} the {@code [monster_layered]} section provides {@code resref}, {@code resref_weapon1},
 * {@code resref_weapon2} and {@code hide_weapons}. Defining a new animation id therefore needs only resources (an INI
 * plus BAM files), not engine changes.</li>
 * <li>Equipment overlays are applied through the virtual {@code EquipWeapon} (called from {@code CItem::Equip} with the
 * animation code derived from the item header). {@code EquipShield} and {@code EquipHelmet} are overridden only by
 * {@code Character} and {@code CharacterOld}, so none of the four supported families has a shield or helmet overlay.
 * {@code MonsterOld} has no {@code EquipWeapon} override either.</li>
 * <li>{@code MonsterLayered} and {@code MonsterLayeredSpell} compare the item's animation code with exactly two
 * strings ({@code resref_weapon1}, {@code resref_weapon2}) and build {@code <resref><code>G1}, {@code G1E},
 * {@code G2}, {@code G2E}. At most two weapon codes can therefore be served per id, and no overlay is drawn on a
 * mismatch.</li>
 * <li>{@code Monster} (0x7###) builds {@code <resref>G1|G2<code>} with a code of up to two characters, and has a
 * branch selected by the ability's "is bullet" flag.</li>
 * </ul>
 * <p>
 * Consequently, weapons, shields and dual-wielding are provided as complete bodies rendered together, with one animation
 * id per equipment combination, rather than relying on engine overlays. Resource names must be generated in a
 * case-insensitive-safe form, since the engine's own literals are mixed-case (e.g. {@code MGo1}).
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
