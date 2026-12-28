# MobCaptains v3.5.0 by PuckiSilver
execute store result score .gametime ps-mob run time query gametime
execute as @e[tag=ps-mob.captain, type=#ps-mob:captains] if score @s ps-mob.persistence <= .gametime ps-mob run function ps-mob:persistence/remove2
# MobCaptains v3.5.0 by PuckiSilver
