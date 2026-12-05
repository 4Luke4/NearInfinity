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
 * against resources of the installed games. The {@code EquipWeapon} overrides, {@code SetAnimationType}, the
 * {@code Unmarshal} functions, {@code CItem::Equip} and {@code CItem::TranslateAnimationType} were compared across the
 * three builds and contain the same instructions, apart from the placement of compiler-generated jump tables. The
 * {@code Monster}, {@code MonsterOld} and {@code MonsterIcewind} constructors, which hold the fixed per-id fallback
 * tables, were compared the same way: BG:EE and BG2:EE are identical, and IWD:EE has the same instruction sequence
 * with the same called symbols and string operands. It differs only in the displacements of its calls and
 * table accesses, since the functions sit at other addresses, and the jump tables and the index table inside the
 * functions hold the same entries relative to the start of the function. The {@code MonsterLayered} and
 * {@code MonsterLayeredSpell} constructors are the same in all three builds in the same sense. Besides string literals
 * and their own vtables, the constructors of these five classes refer to eight named objects (every RIP-relative
 * operand of theirs resolves to a symbol or a string), all of which were read in the three builds.
 * {@code CGameSprite::DIR_N} and {@code DIR_NNE}, {@code CVidPalette::SHADOW_ENTRY} (byte 1) and
 * {@code CVidPalette::TYPE_RANGE} (word 0x0100) are constants with the same values in all three builds; so is the
 * whole {@code DIR_*} family: {@code S}=0, {@code SSW}=1, {@code SW}=2, {@code SWW}=3, {@code W}=4, {@code NWW}=5,
 * {@code NW}=6, {@code NNW}=7, {@code N}=8, {@code NNE}=9, {@code NE}=10, {@code NEE}=11, {@code E}=12,
 * {@code SEE}=13, {@code SE}=14, {@code SSE}=15. The rest is runtime state: the {@code g_pBaldurChitin} pointer, the
 * security cookie, the MFC string {@code _afxPchNil}, and {@code CGameAnimationType::MIRROR_BAM}. The last is an
 * integer in the zero-initialized part of {@code .data}. Of its 307 references in each build, 303 are comparisons, 3
 * are loads and one is a store; none takes its address, and no pointer to it exists in the image. The store is in
 * {@code CBaldurChitin::LoadOptions}, which sets it from the {@code Sprite Mirror} key of the {@code Program Options}
 * section (read through {@code BGGetPrivateProfileInt}, with the current value, so 0, as default);
 * {@code SaveOptions} writes it back. When it is non-zero, the {@code MonsterIcewind} and {@code MonsterLayered}
 * constructors skip the east BAMs and their {@code ChangeDirection} mirrors the west ones, so such a creature needs no
 * east halves. The {@code MonsterLayeredSpell} and {@code MonsterOld} constructors compare it right before loading
 * the {@code G1E} BAM, which was not followed further; {@code Monster} does not refer to it. The BG:EE and BG2:EE
 * executables are distinct files, so these comparisons involve three independent binaries. Class and method names
 * are the engine's own symbol names. BG:SoD runs on the BG:EE executable: the Steam install of BG:EE ships SoD as
 * the data archive {@code dlc/sod-dlc.zip}, which contains no executable or library, and its {@code Baldur.exe} is the
 * inspected build. That EET runs on the BG2:EE executable is taken from the premise of this tool and was not verified
 * here.
 * </p>
 * <ul>
 * <li>{@code CGameAnimationType::SetAnimationType} selects the engine class from the animation id alone, using fixed
 * code. {@code 0x2###} maps to {@code MonsterLayeredSpell}, {@code 0x8###} to {@code MonsterLayered} and {@code 0xE###}
 * to {@code MonsterIcewind}. Ids in {@code 0x7###} map to {@code MonsterOld} for a fixed set of sub-ranges and to
 * {@code Monster} otherwise. {@link AnimationInfo.Type#MONSTER_OLD} and {@link AnimationInfo.Type#MONSTER} reproduce
 * this split exactly: the engine's decision, executed from its machine code for every id in {@code 0x7000-0x7FFF} in
 * all three builds, matches the ranges defined there for BG:EE, BG:SoD, BG2:EE, IWD:EE and EET. A new id cannot change
 * which class handles it.</li>
 * <li>Every supported class first tries to load an INI resource named after the animation id (four lowercase hex
 * digits, e.g. {@code e265}). The INI must contain {@code [general]} and the class section, which is
 * {@code [monster_layered]} (0x8###), {@code [monster_layered_spell]} (0x2###), {@code [monster]} or
 * {@code [monster_old]} (0x7###) or {@code [monster_icewind]} (0xE###); all of them read a {@code resref} key, the
 * prefix of the BAM names. If the INI or its class section is missing, the constructor falls back to fixed per-id
 * tables. A new animation id can therefore be defined with resources only (an INI plus BAM files). Vanilla INIs with
 * the class section and {@code resref} were read for 0x7### ({@code 7a00}, {@code 7f14}), 0xE### ({@code e265}) and
 * 0x8### ({@code 8000}). The vanilla 0x2### INIs use {@code [monster_layered]}, which {@code MonsterLayeredSpell}
 * does not read, so vanilla 0x2### ids come from the fallback table. For this family the INI path is established from
 * the code only, but in all three builds: {@code MonsterLayeredSpell::Unmarshal} loads the INI, reads
 * {@code [general]} through the common routine, then looks up the {@code monster_layered_spell} section and reads
 * {@code resref} from it. No vanilla resource demonstrates it.</li>
 * <li>The engine does not look up {@code ANIMATE.IDS} to render a creature. The executables contain no string
 * {@code animate} (searched case-insensitively, as ASCII and as UTF-16LE, in all three builds), and the selection of
 * the animation class and of the INI resource above uses the numeric id only. The id list loader
 * ({@code CAIIdList}: both {@code LoadList} overloads and both constructors) is called, in all three builds and
 * including static functions, only from: the {@code CAIScriptFile} constructor, which loads {@code TRIGGER},
 * {@code ACTION} and {@code OBJECT}; the {@code CRuleTables} constructor, which loads seven lists held in static
 * strings ({@code NO_DECODE_LIST}, {@code INSTANT_ACTIONS}, {@code ALLOW_WHILE_SLEEPING_ACTIONS},
 * {@code CHASE_ACTIONS}, {@code VEF_PROJECTILES}, {@code PROJECTILES} and {@code STATS}); the {@code CInfGame}
 * constructor, which loads {@code SAVE_OBJECT_LIST_NAME}; and {@code CAIScriptFile::ParseInt}/{@code DecompileInt},
 * which receive the list name as a parameter. The name given to those two comes from the parameter specification in
 * {@code ACTION.IDS} and {@code TRIGGER.IDS}, which is data: the {@code ACTION.IDS} of all three games declares
 * {@code Polymorph(I:AnimationType*Animate)}. Only the symbol names of those static strings were read, not their
 * literal values; no literal in the executables spells {@code animate}. Therefore {@code ANIMATE.IDS} matters only
 * for the symbolic names used when scripts are compiled or decompiled, and for Near Infinity itself, which reads it to
 * name animations. An animation id missing from {@code ANIMATE.IDS} is still resolved by the engine through its
 * numeric value; whether the script compiler accepts a bare number was not traced.</li>
 * <li>The {@code animation_type} key of {@code [general]} is written but never read. The engine's {@code Marshal}
 * routine emits {@code animation_type=%04x} in its {@code [general]} output, and that format string is the only
 * occurrence of the name in the executables. The routine that reads {@code [general]}
 * ({@code CGameAnimationType::Unmarshal(CMemINISection*)}, 1286 bytes in all three builds) decodes keys by their first
 * four characters ({@code OUTL}, {@code BRIG}, {@code COMB}, {@code MOVE}, {@code HEIG}, {@code LIGH}, {@code ELLI},
 * {@code WALK}, {@code MULT}, {@code SOUN}, {@code COLO}, {@code PERS}, {@code CAST}, {@code NEW_}) and compares a few
 * exact names ({@code combat_round_0} to {@code combat_round_4}, {@code color_blood}, {@code color_chunks},
 * {@code sound_freq}, {@code sound_ref}); neither covers {@code animation_type}. The packed token {@code ANIM} does
 * not occur anywhere in the code section of any of the three builds, and the name occurs nowhere else in the image,
 * so no other routine can compare against it. The key is therefore not read, and an INI does not depend on it.</li>
 * <li>{@code Monster}, {@code MonsterOld} and {@code MonsterIcewind} match INI keys through a token made of the key's
 * first four characters (case-insensitive; for example {@code resref} is recognized as {@code RESR}).
 * {@code MonsterLayered} compares exact lowercase key names and reads {@code resref}, {@code resref_weapon1},
 * {@code resref_weapon2} and {@code hide_weapons}. {@code MonsterLayeredSpell} mixes both: tokens for most keys, and
 * exact names for {@code resref}, {@code resref_weapon1} and {@code resref_weapon2}.</li>
 * <li>Equipment overlays are applied through the virtual {@code EquipWeapon} (called from {@code CItem::Equip} with a
 * code derived from the item header's animation field). {@code EquipShield} and {@code EquipHelmet} are overridden only
 * by {@code Character} and {@code CharacterOld}, so none of the four supported families has a shield or helmet
 * overlay. {@code MonsterOld} has no {@code EquipWeapon} override either.</li>
 * <li>{@code CItem::Equip} dispatches on the type returned by {@code CItem::TranslateAnimationType} (armor, helmet,
 * shield or weapon) to the matching virtual method. The equipment index it takes follows the game's {@code SLOTS.IDS}
 * (for example 0 amulet, 1 armor, 6 helmet, 9 shield, 10 fist, 35-38 the four weapon slots), not the slot order of the
 * CRE file. Evidence: the sprite's equipment array has 39 entries ({@code CGameSprite::RemoveBags} iterates exactly
 * that many) and is directly followed by the selected-weapon byte, which {@code RemoveBags} resets to 10; the selected
 * weapon is equipped separately from the ten fixed indices 0-9 that {@code CGameSprite::EquipAll} handles;
 * {@code CGameSprite::DisableOffhand} tests the flags of the item at the selected index; {@code CItem::Equip} calls
 * {@code DisableOffhand} for index 9, and unequips index 9 when the item is two-handed (bit 1); and vanilla creatures
 * keep their weapons in CRE slot 9 while their animation codes match {@code resref_weapon1/2} exactly (for example the
 * gnoll halberd {@code HALB01}, code {@code HB}). {@code EquipAll} and {@code SelectWeaponAbility} also call
 * {@code CItem::Equip} for the launcher that {@code CGameSprite::GetLauncher} returns for the selected ability, so a
 * launcher is a separate item with its own animation code. The weapon path has a second {@code EquipWeapon} call site
 * for a weapon-type item placed in the shield slot (index 9), i.e. an off-hand weapon: it appends {@code "O"} to the
 * code and sets item flag bit 10 ({@code "Off-handed"} in NI). Only {@code Character} tests that bit (it alone has
 * {@code EquipOffHWeapon} and {@code Equip1HWeapon}); the supported overrides read the flags only to test bit 7
 * ({@code "Left-handed"}).</li>
 * <li>{@code MonsterLayered} and {@code MonsterLayeredSpell} compare the item's animation code with exactly two
 * strings ({@code resref_weapon1}, {@code resref_weapon2}) and build {@code <resref><code>G1}, {@code G1E},
 * {@code G2} and {@code G2E}. At most two weapon codes can be served per id, and no overlay is drawn on a
 * mismatch.</li>
 * <li>{@code Monster} builds {@code <resref>G1<code>} and {@code <resref>G2<code>}, with a code of up to two
 * characters (for example {@code MFIGG1AX}, {@code MKULG1SL}). It also reads the word at offset 0x0A of the
 * ability's animation block (the {@code "Is bullet?"} field at ability offset 0x36) and stores 4 in one member of the
 * animation object and 0x34 in another when it is non-zero, or 3 and 0x33 when it is zero. In the BG2:EE data a sling
 * ({@code SLNG01}) has that field set while a bow ({@code BOW01}) and a crossbow ({@code XBOW01}) do not. How the two
 * members are used afterwards is described next. The function contains the same instructions in all three builds.</li>
 * <li>The two members written by the bullet branch are the current shoot cycle group and the current shoot split
 * character: the engine names their setters {@code SetCurrentShootSequence} and {@code SetCurrentShootSplit}, and the
 * constructor initializes them to 3 and {@code '3'}. The class reads them only in {@code SetSequence}: for the shoot
 * sequence it opens the BAM named {@code <resref>G2} followed by the split character and plays the cycle group
 * (cycles 9N to 9N+8, selected by direction) given by the first member. Unless something else writes them, a weapon
 * without a bullet ability therefore shoots with {@code <resref>G23} and one with a bullet ability (a sling) with
 * {@code <resref>G24}. The only caller of the two setters is {@code CGameSprite::SetSequence}, and only when the
 * animation id is {@code 0x7F3D} ({@code MELISSAN} in the BG2:EE {@code ANIMATE.IDS}): for that id it rolls 0-99 on
 * every attack and plays slash below 25, backslash below 50, jab below 75, otherwise the shoot sequence, with group 3
 * and {@code '3'} below 88 and group 4 and {@code '4'} from 88. The call sites are the same in all three builds.</li>
 * <li>The body BAMs of {@code Monster} are chosen by {@code SetSequence} from the engine's sequence id
 * ({@code CGameSprite::SEQ_*}, identical in all builds). The name is {@code <resref>G1} or {@code <resref>G2},
 * followed by one digit or nothing, and the cycle group the sequence plays: awake {@code G17} (group 7), cast
 * {@code G26} (6), conjure {@code G25} (5), damage {@code G13} (3), die {@code G14} (4), head turn {@code G12} (2),
 * ready, emerge and hide {@code G1} (1), shoot {@code G23} or {@code G24} (3 or 4, see above), twitch {@code G15} (5),
 * walk {@code G11} (0), attack slash {@code G2} (0), attack backslash {@code G21} (1), attack jab {@code G22} (2) and
 * sleep {@code G16} (6). The vanilla BAMs agree: for example {@code MRAKG11} has pixel data only in cycle group 0,
 * {@code MRAKG12} in group 2 and {@code MRAKG26} in group 6, and every file of a family keeps the full group numbering
 * ({@code MRAKG11}-{@code MRAKG15} and {@code MRAKG1} have 54 cycles, {@code MRAKG2}, {@code MRAKG21}-{@code MRAKG26}
 * have 63). {@code SetSequence} has no case for the plain {@code SEQ_ATTACK} id (0), so what is played for it was not
 * traced. Only the sleep and awake cases build the {@code G16} and {@code G17} names. The tables are the same in all
 * three builds.</li>
 * <li>{@code MonsterIcewind} builds {@code <resref><letter><seq>} and the east-facing variant
 * {@code <resref><letter><seq>E} for the twelve sequence codes {@code A1}, {@code A2}, {@code A3}, {@code A4},
 * {@code Gu}, {@code Sl}, {@code GH}, {@code Sd}, {@code Sc}, {@code Sp}, {@code Ca} and {@code Wk}. The letter is the
 * first character of the item's animation code; there is no list of allowed letters, so the overlay depends only on
 * which BAM files exist (for example
 * {@code MBA1AA1} and {@code MBA1MGH}). No overlay is built for the death and twitch sequences.</li>
 * <li>The body BAMs of {@code MonsterIcewind} are {@code <resref>} plus a two-character code, and the same code
 * followed by {@code E} for the east half; the constructor skips the east halves when the global {@code MIRROR_BAM}
 * is set. The constructor loads the east half of {@code A3} (the jab sequence) from {@code <resref>A2E}, not from
 * {@code <resref>A3E}, while the overlays built by {@code EquipWeapon} do use {@code A3E}. {@code SetSequence}
 * selects one BAM per sequence id: attack slash {@code A1}, attack backslash {@code A2}, attack jab {@code A3}, shoot
 * {@code A4}, awake {@code Gu}, sleep {@code Sl}, die {@code De}, damage {@code GH}, head turn {@code Sd}, ready,
 * emerge and hide {@code Sc}, conjure {@code Sp}, cast {@code Ca}, twitch {@code Tw} and walk {@code Wk}. If the slot
 * of backslash, jab, shoot, conjure or cast holds no resource, the engine selects another one: {@code A1} for
 * {@code A2}, {@code A2} for {@code A3} (the first fallback; the code beyond it was not followed), and {@code Sc} for
 * {@code A4}, {@code Sp} and {@code Ca}. The overlay codes are therefore the body codes without {@code De} and
 * {@code Tw}. The mapping and the fallbacks are the same in all three builds.</li>
 * <li>Overlay BAMs share the cycle layout of the body BAMs, as far as the engine is concerned. In
 * {@code ChangeDirection} the body cell and the weapon overlay cell (the ones {@code EquipWeapon} fills) receive
 * exactly the same cycle number. {@code Monster} plays cycle {@code 9*group + direction}, and for the directions past
 * a threshold the mirrored cycle {@code 9*group + 16 - direction}, inside the same BAM. {@code MonsterLayered} plays
 * {@code 8*group + direction/2} and {@code MonsterIcewind} {@code direction/2}; both switch to the east BAM past the
 * threshold (the same choice for body and overlay), or, when {@code MIRROR_BAM} is set, stay on the west BAM and use
 * {@code (17 - direction)/2}. These three functions are the same in all three builds. The frame counters are not
 * shared: {@code Monster::IncrementFrame} calls slot 0 of {@code CVidCell}, {@code FrameAdvance}, which only
 * increments the cell's own counter, on the body, the secondary body and the overlay cell in turn. The vanilla BAMs
 * mostly agree. For each resref of the vanilla animation INIs of a family, every BAM named like an overlay of it was
 * compared with its body (base game resources; the SoD archive of BG:EE was not scanned). {@code Monster}: 16, 28 and
 * 40 pairs in BG:EE, BG2:EE and IWD:EE; {@code MonsterLayered}: 36 in each; {@code MonsterIcewind}: 208, 268 and
 * 724. All pairs have the same number of cycles, except two {@code MonsterLayered} pairs in each game
 * ({@code UVOLMG1} has 48 cycles against 40 for {@code UVOLG1}) and five {@code MonsterIcewind} pairs in IWD:EE
 * ({@code MLIZCSC} has 8 against 5 for {@code MLIZSC}). The frames per cycle are identical for most pairs but not for
 * all: for example {@code MASGG1BW} has 91 frames in cycles 18 and 19 where {@code MASGG1} has 93, and
 * {@code MLIZCSD} has 74 frames where {@code MLIZSD} has 30. Equal frame counts are therefore the common case, not a
 * rule the data enforces. What the engine does when the counts differ was not traced; nor was the formula of
 * {@code MonsterLayeredSpell::ChangeDirection}, which is identical across the three builds but was not compared with
 * the one of {@code MonsterLayered}.</li>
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
