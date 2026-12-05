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
