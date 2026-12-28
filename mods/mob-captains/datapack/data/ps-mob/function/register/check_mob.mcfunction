# MobCaptains v3.5.0 by PuckiSilver
execute if score .cool_down ps-mob matches 1.. run return 0
scoreboard players add .failure ps-mob 1
execute at @s if entity @e[type=marker, limit=1, distance=..24, tag=ps-mob.block_area] run return 0
execute unless predicate ps-mob:should_spawn run return 0
function ps-mob:register/random with storage ps:mob random
execute if score #random ps-mob <= .weight_common ps-mob.config run function ps-mob:convert/common
scoreboard players operation #random ps-mob -= .weight_common ps-mob.config
execute if score #random ps-mob matches ..0 run return 1
execute if score #random ps-mob <= .weight_uncommon ps-mob.config run function ps-mob:convert/uncommon
scoreboard players operation #random ps-mob -= .weight_uncommon ps-mob.config
execute if score #random ps-mob matches ..0 run return 1
execute if score #random ps-mob <= .weight_rare ps-mob.config run function ps-mob:convert/rare
scoreboard players operation #random ps-mob -= .weight_rare ps-mob.config
execute if score #random ps-mob matches ..0 run return 1
execute if score #random ps-mob <= .weight_legendary ps-mob.config run function ps-mob:convert/legendary
# MobCaptains v3.5.0 by PuckiSilver
