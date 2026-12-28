# MobCaptains v3.5.0 by PuckiSilver
schedule function ps-mob:register/tick_1s 1s replace
execute if score .cool_down ps-mob matches 1.. run scoreboard players remove .cool_down ps-mob 1
execute unless score .cool_down ps-mob matches 1.. as @e[type=#ps-mob:captains, tag=!ps-mob, tag=!smithed.entity] run function ps-mob:register/check_mob
tag @e[type=#ps-mob:captains, tag=!ps-mob, tag=!smithed.entity] add ps-mob
# MobCaptains v3.5.0 by PuckiSilver
