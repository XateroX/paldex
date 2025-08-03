package com.example.paldex.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.paldex.R

class PokeDexClass(
    var entries:ArrayList<PokeDexEntry> = ArrayList<PokeDexEntry>(),
    var uniqueId:Int = Math.floor(Math.random().toDouble()*100000000).toInt(),
)
{
    //var entries  = ArrayList<PokeDexEntry>()
    var typeList = ArrayList<String>()
    var typeColorList = ArrayList<Color>()
    var typeIconList = ArrayList<Int>()
    var pokemonComparrisonList = mutableStateListOf<String>()

    init{
        typeList.add("Normal")
        typeColorList.add(Color.Gray)
        typeList.add("Fighting")
        typeColorList.add(Color(0xFACC0E34))
        typeList.add("Flying")
        typeColorList.add(Color(0xFF9DE3EC))
        typeList.add("Poison")
        typeColorList.add(Color(0xFF9C27B0))
        typeList.add("Ground")
        typeColorList.add(Color(0xFFAF964A))
        typeList.add("Rock")
        typeColorList.add(Color(0xFFCAC6A2))

        typeList.add("Bug")
        typeColorList.add(Color(0xFF9CE255))
        typeList.add("Ghost")
        typeColorList.add(Color(0xFF673AB7))
        typeList.add("Steel")
        typeColorList.add(Color(0xFFACACAC))
        typeList.add("Fire")
        typeColorList.add(Color(0xFFFF5722))
        typeList.add("Water")
        typeColorList.add(Color(0xFF03A9F4))
        typeList.add("Grass")
        typeColorList.add(Color(0xFF60B101))

        typeList.add("Electric")
        typeColorList.add(Color(0xffffeb46))
        typeList.add("Psychic")
        typeColorList.add(Color(0xFFED81FF))
        typeList.add("Ice")
        typeColorList.add(Color(0xFF00BCD4))
        typeList.add("Dragon")
        typeColorList.add(Color(0xFF3F51B5))
        typeList.add("Dark")
        typeColorList.add(Color(0xFF000000))



        typeIconList.add(R.drawable.normal)
        typeIconList.add(R.drawable.fighting)
        typeIconList.add(R.drawable.flying)
        typeIconList.add(R.drawable.poison)
        typeIconList.add(R.drawable.ground)
        typeIconList.add(R.drawable.rock)

        typeIconList.add(R.drawable.bug)
        typeIconList.add(R.drawable.ghost)
        typeIconList.add(R.drawable.steel)
        typeIconList.add(R.drawable.fire)
        typeIconList.add(R.drawable.water)
        typeIconList.add(R.drawable.grass)

        typeIconList.add(R.drawable.electric)
        typeIconList.add(R.drawable.psychic)
        typeIconList.add(R.drawable.ice)
        typeIconList.add(R.drawable.dragon)
        typeIconList.add(R.drawable.dark)
    }

    fun allEntries():List<PokeDexEntry>
    {
        return entries.toList()
    }

    fun getTypeIcon(ind:Int):Int
    {
        return typeIconList.get(ind)
    }

    fun getEntryByName(name:String):PokeDexEntry
    {
        for (entry in entries)
        {
            if (entry.name == name)
            {
                return entry
            }
        }
        return PokeDexEntry("Null")
    }

    // SORTING ALGORITHMS
    public fun levenshteinDistance(s: String, t: String): Int {
        val m = s.length
        val n = t.length

        val distance = Array(m + 1) { IntArray(n + 1) }

        for (i in 0..m) {
            distance[i][0] = i
        }

        for (j in 0..n) {
            distance[0][j] = j
        }

        for (j in 1..n) {
            for (i in 1..m) {
                val substitutionCost = if (s[i - 1] == t[j - 1]) 0 else 1

                distance[i][j] = minOf(
                    distance[i - 1][j] + 1,     // deletion
                    distance[i][j - 1] + 1,     // insertion
                    distance[i - 1][j - 1] + substitutionCost   // substitution
                )
            }
        }

        return distance[m][n]
    }
}


class PokeDexEntry(
    name:String,
    types:ArrayList<Int> = arrayListOf(-1),
    hp:Int    = -1,
    atk:Int   = -1,
    def:Int   = -1,
    spatk:Int = -1,
    spdef:Int = -1,
    sp:Int    = -1,
)
{
    var name:String = name
    var types:ArrayList<Int> = types
    var hp:Int    = hp
    var atk:Int   = atk
    var def:Int   = def
    var spatk:Int = spatk
    var spdef:Int = spdef
    var sp:Int    = sp
}
