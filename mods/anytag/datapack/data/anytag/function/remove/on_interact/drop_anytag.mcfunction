summon item ~ ~ ~ {Tags:["anytag.drop_init"],Item:{id:"minecraft:firework_rocket",count:1,components:{"minecraft:custom_name":"","minecraft:item_name":"","minecraft:lore":["Tag Anything, Anywhere"],"minecraft:custom_model_data":{floats:[9380001f]},"minecraft:custom_data":{anytag:{}},"minecraft:tooltip_display":{hidden_components:["minecraft:fireworks"]}}}}

data modify entity @e[type=item,tag=anytag.drop_init,limit=1,sort=nearest] Item.components."minecraft:custom_name" set from entity @s CustomName

tag @e[type=item,tag=anytag.drop_init,limit=1,sort=nearest] remove anytag.drop_init

kill @s
