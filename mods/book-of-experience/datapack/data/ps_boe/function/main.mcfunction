# which hand holds the book
data remove storage ps_boe:temp book
execute if data entity @s equipment.offhand.components."minecraft:custom_data".ps_boe run data modify storage ps_boe:temp book set value {slot:"weapon.offhand"}
execute if data storage ps_boe:temp book store result score .xp ps_boe run data get entity @s equipment.offhand.components."minecraft:custom_data".ps_boe
execute if data entity @s SelectedItem.components."minecraft:custom_data".ps_boe run data modify storage ps_boe:temp book set value {slot:"weapon.mainhand"}
execute if data entity @s SelectedItem.components."minecraft:custom_data".ps_boe store result score .xp ps_boe run data get entity @s SelectedItem.components."minecraft:custom_data".ps_boe

execute if data storage ps_boe:temp book if score @s ps_boe matches 2 run function ps_boe:take_1
execute if data storage ps_boe:temp book if score @s ps_boe matches 3 run function ps_boe:take_3
execute if data storage ps_boe:temp book if score @s ps_boe matches 9 run function ps_boe:take_10
execute if data storage ps_boe:temp book if score @s ps_boe matches 4 run function ps_boe:take_30
execute if data storage ps_boe:temp book if score @s ps_boe matches 5 run function ps_boe:take_all

execute if data storage ps_boe:temp book if score @s ps_boe matches 6 run function ps_boe:store_1
execute if data storage ps_boe:temp book if score @s ps_boe matches 10 run function ps_boe:store_3
execute if data storage ps_boe:temp book if score @s ps_boe matches 11 run function ps_boe:store_10
execute if data storage ps_boe:temp book if score @s ps_boe matches 7 run function ps_boe:store_30
execute if data storage ps_boe:temp book if score @s ps_boe matches 8 run function ps_boe:store_all

scoreboard players reset @s ps_boe
execute unless data storage ps_boe:temp book run return 0
execute store result storage ps_boe:temp book.xp int 1 run scoreboard players get .xp ps_boe
function ps_boe:book_store with storage ps_boe:temp book
