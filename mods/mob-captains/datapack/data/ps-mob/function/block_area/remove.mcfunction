# MobCaptains v3.5.0 by PuckiSilver
execute store result score .gametime ps-mob run time query gametime
execute as @e[tag=ps-mob.block_area, type=marker] if score @s ps-mob.block_area <= .gametime ps-mob run kill @s
# MobCaptains v3.5.0 by PuckiSilver
