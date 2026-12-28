#New
execute unless entity @s[tag=processed] run function wither_rework:wither/attack/3/explosion_effect/new

#Animation
execute if score @s c.data.lifetime matches 1 run data merge entity @s {item:{id:"minecraft:poisonous_potato",count:1,components:{"minecraft:custom_model_data":{floats:[9f]}}},transformation:{scale:[2f,2f,2f]},interpolation_duration:2,start_interpolation:0}
execute if score @s c.data.lifetime matches 3 run data merge entity @s {item:{id:"minecraft:poisonous_potato",count:1,components:{"minecraft:custom_model_data":{floats:[10f]}}},transformation:{scale:[3f,3f,3f]},interpolation_duration:3,start_interpolation:0}
execute if score @s c.data.lifetime matches 5 run data merge entity @s {item:{id:"minecraft:poisonous_potato",count:1,components:{"minecraft:custom_model_data":{floats:[11f]}}},transformation:{scale:[4f,4f,4f]},interpolation_duration:4,start_interpolation:0}
execute if score @s c.data.lifetime matches 7 run data merge entity @s {item:{id:"minecraft:poisonous_potato",count:1,components:{"minecraft:custom_model_data":{floats:[12f]}}},transformation:{scale:[4.5f,4.5f,4.5f]},interpolation_duration:10,start_interpolation:0}
execute if score @s c.data.lifetime matches 10 run data merge entity @s {item:{id:"minecraft:poisonous_potato",count:1,components:{"minecraft:custom_model_data":{floats:[13f]}}},transformation:{scale:[4.5f,4.5f,4.5f]},interpolation_duration:10,start_interpolation:0}
execute if score @s c.data.lifetime matches 13 run data merge entity @s {item:{id:"minecraft:poisonous_potato",count:1,components:{"minecraft:custom_model_data":{floats:[14f]}}},transformation:{scale:[5f,5f,5f]},interpolation_duration:10,start_interpolation:0}

#Hard kill
execute if score @s c.data.lifetime matches 18.. run kill @s

#Add
scoreboard players add @s c.data.lifetime 1