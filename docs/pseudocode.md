# Monopoly Complete Turn Pseudocode

This pseudocode describes one player's complete turn and the movement-resolution
process. It includes doubles, Chance and Community Chest cards, jail entry and
jail exit, and final landing recording.

## Constants

```text
BOARD_SIZE = 40
GO_POSITION = 0
JAIL_POSITION = 10
GO_TO_JAIL_POSITION = 30
MAX_CONSECUTIVE_DOUBLES = 3
MAX_TURNS_IN_JAIL = 3
JAIL_FINE = 50
```

## Complete Turn

```text
PROCEDURE CompleteTurn(player, board, dice, jailStrategy)
    player.consecutiveDoubles = 0
    player.sentToJailThisTurn = FALSE

    IF player.isInJail THEN
        jailStrategy.ResolveJailTurn(player)

        IF player.isInJail THEN
            RECORD TurnResult(position = JAIL_POSITION, jailStatus = IN_JAIL)
            RETURN JAIL_POSITION
        END IF
    END IF

    WHILE TRUE DO
        roll = dice.RollTwoDice()

        RECORD DiceResult

        IF roll.IsDoubles() THEN
            player.consecutiveDoubles = player.consecutiveDoubles + 1

            IF player.consecutiveDoubles >= MAX_CONSECUTIVE_DOUBLES THEN
                SendPlayerToJail(player, board, GO_TO_JAIL_POSITION)
                RECORD TurnResult(position = JAIL_POSITION,
                                  reason = THREE_CONSECUTIVE_DOUBLES)
                RETURN JAIL_POSITION
            END IF
        ELSE
            player.consecutiveDoubles = 0
        END IF

        finalPosition = ResolveMovement(player, roll.total, board)

        IF player.sentToJailThisTurn THEN
            RECORD TurnResult(position = JAIL_POSITION,
                              reason = LANDING_ON_GO_TO_JAIL_OR_CARD)
            RETURN JAIL_POSITION
        END IF

        IF NOT roll.IsDoubles() THEN
            BREAK
        END
    END WHILE

    player.consecutiveDoubles = 0
    RECORD TurnResult(position = player.position)
    RETURN player.position
END PROCEDURE
```

## Movement Resolution

```text
PROCEDURE ResolveMovement(player, steps, board)
    startingPosition = player.position
    currentPosition = startingPosition

    IF steps >= 0 THEN
        FOR step = 1 TO steps DO
            currentPosition = (currentPosition + 1) MOD BOARD_SIZE
            player.position = currentPosition

            IF currentPosition = GO_POSITION THEN
                player.money = player.money + 200
            END IF
        END FOR
    ELSE
        FOR step = 1 TO ABS(steps) DO
            currentPosition = (currentPosition - 1) MOD BOARD_SIZE
            player.position = currentPosition
        END FOR
    END IF

    ResolveLanding(player, currentPosition, board)

    RETURN player.position
END PROCEDURE
```

The loop increments the landing counter after the final position is resolved,
not at every board square crossed. This prevents intermediate GO and Chance
passes from being counted as final landings. Money awarded when passing or
landing on GO is an independent economy effect.

## Landing and Card Resolution

```text
PROCEDURE ResolveLanding(player, position, board)
    square = board.GetSquare(position)
    cardActionMovedPlayer = FALSE

    IF square = NULL THEN
        RETURN
    END IF

    CASE square.type OF
        GO_TO_JAIL:
            SendPlayerToJail(player, board, position)

        CHANCE:
            card = board.chanceDeck.Draw()
            cardActionMovedPlayer = ResolveCard(player, card, board)

        COMMUNITY_CHEST:
            card = board.communityChestDeck.Draw()
            cardActionMovedPlayer = ResolveCard(player, card, board)

        GO:
            player.money = player.money + 200

        TAX:
            player.money = player.money - square.taxAmount

        DEFAULT:
            NO_SPECIAL_MOVEMENT_OR_JAIL_EFFECT
    END CASE

    IF player.sentToJailThisTurn THEN
        RETURN
    END IF

    IF cardActionMovedPlayer THEN
        RETURN
    END IF

    RecordFinalLanding(board, player, player.position)
END PROCEDURE
```

If Chance or Community Chest moves the player to another position, `ResolveCard`
must perform that movement and must still apply the final destination's landing
effect. The same final landing recording rule applies after card movement.

```text
PROCEDURE ResolveCard(player, card, board)
    CASE card.action OF
        ADVANCE_TO_GO:
            player.position = GO_POSITION
            player.money = player.money + 200
            ResolveLanding(player, player.position, board)
            RETURN TRUE

        MOVE_TO_POSITION:
            player.position = card.destination
            ResolveLanding(player, player.position, board)
            RETURN TRUE

        MOVE_BY_SPACES:
            ResolveMovement(player, card.offset, board)
            RETURN TRUE

        GO_TO_JAIL:
            SendPlayerToJail(player, board, GO_TO_JAIL_POSITION)

        GET_OUT_OF_JAIL_FREE:
            player.getOutOfJailFreeCards =
                player.getOutOfJailFreeCards + 1

        COLLECT_MONEY:
            player.money = player.money + card.amount

        PAY_MONEY:
            player.money = player.money - card.amount

        COLLECT_FROM_PLAYERS:
            player.money = player.money +
                card.amount * board.activePlayerCount

        DEFAULT:
            NO_EFFECT
    END CASE

    IF card.action IS NOT GET_OUT_OF_JAIL_FREE THEN
        board.currentCardDeck.Discard(card)
    END IF

    RETURN FALSE
END PROCEDURE
```

For a card that sends the player to Jail, `ResolveCard` calls
`SendPlayerToJail` and the turn ends. A Get Out of Jail Free card remains with
the player and is not returned to the discard pile until used or transferred.

## Jail Rules

```text
PROCEDURE SendPlayerToJail(player, board, sourcePosition)
    player.isInJail = TRUE
    player.position = JAIL_POSITION
    player.jailTurns = 0
    player.sentToJailThisTurn = TRUE

    RECORD sourcePosition
    RecordFinalLanding(board, player, JAIL_POSITION)
END PROCEDURE
```

The jail position is recorded when the player is sent to jail. The source square
is retained in the turn event for reporting but is not added to the landing
counter as though it were the final landing.

```text
PROCEDURE ResolveJailTurn(player)
    roll = dice.RollTwoDice()
    RECORD DiceResult

    IF player.getOutOfJailFreeCards > 0 THEN
        player.getOutOfJailFreeCards =
            player.getOutOfJailFreeCards - 1
        player.isInJail = FALSE
        player.jailTurns = 0
        RETURN
    END IF

    IF roll.IsDoubles() THEN
        player.isInJail = FALSE
        player.jailTurns = 0
        ResolveMovement(player, roll.total, board)
        RETURN
    END IF

    player.jailTurns = player.jailTurns + 1

    IF player.jailTurns >= MAX_TURNS_IN_JAIL THEN
        player.money = player.money - JAIL_FINE
        player.isInJail = FALSE
        player.jailTurns = 0
        ResolveMovement(player, roll.total, board)
        RETURN
    END IF
END PROCEDURE
```

The jail strategy may vary the configured exit policy. The required invariant is
that a jailed player leaves on a Get Out of Jail Free card, a doubles roll, or
the maximum-turn payment rule.

## Final Landing Counter Update

```text
PROCEDURE RecordFinalLanding(board, player, position)
    square = board.GetSquare(position)

    IF square = NULL THEN
        RETURN
    END IF

    board.landingCounts[position] =
        board.landingCounts[position] + 1

    board.totalMoves =
        board.totalMoves + 1

    RECORD FinalLandingEvent(
        playerName = player.name,
        position = position,
        squareName = square.name,
        squareType = square.type
    )
END PROCEDURE
```

Final landing recording must occur once after all movement and card effects are
resolved. It must not occur again for intermediate spaces crossed during normal
movement or for the source square of a Go to Jail or card movement.
