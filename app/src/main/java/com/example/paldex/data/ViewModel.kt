package com.example.paldex.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.paldex.api_consumption.DEXApi
import com.example.paldex.apiconsumption.DexData
import com.example.paldex.apiconsumption.PokeDexEntryData
import com.example.paldex.apiconsumption.SimpleData
import kotlinx.coroutines.launch
import java.io.File
import org.json.JSONObject
import kotlin.reflect.typeOf

class AppViewModel(context: Context): ViewModel() {
    val context = context

    var dex:PokeDexClass = PokeDexClass(arrayListOf<PokeDexEntry>(), -1)
    var dexList:ArrayList<PokeDexClass> = ArrayList<PokeDexClass>()
    var selectedType by mutableStateOf(-1)
    var matchupPolarity by mutableStateOf(1)
    var findingDex by mutableStateOf(false)

    var csrf_token = ""

    init{
        try {
            loadDex()
            assignStatsToDex()
            //dexList.add(dex)
        }
        catch(e:Exception){
            println("uniquec "+e)
        }
        get_token()
    }

    fun assignStatsToDex()
    {
        for (i in 0..dex.entries.size-1)
        {
            val pokemon = dex.entries.get(i)
            val stats = getPokemonStats(pokemon.name)
            try {
                pokemon.hp    = stats[0]
                pokemon.atk   = stats[1]
                pokemon.def   = stats[2]
                pokemon.spatk = stats[3]
                pokemon.spdef = stats[4]
                pokemon.sp    = stats[5]
                dex.entries.removeAt(i)
                dex.entries.add(i,pokemon)
                //println("hp ," + pokemon.hp + " now hp, " + dex.entries.get(i).hp)
            }catch (e:Exception){
                println("uniquea "+e)
            }
        }
    }

    fun getTypeChart(a:Int, b:Int):Float
    {
        if ((a == -1) or (b == -1))
        {
            return 1.0f
        }

        val resId = context.resources.getIdentifier("typechartgen5", "raw", context.packageName)
        val inputStream = context.resources.openRawResource(resId)
        val reader = inputStream.reader()
        val content = reader.readText()
        println(content.split("\n").size)
        println("Row: " + content.split("\n").get(a+1))
        println("Val: " + content.split("\n").get(a+1).split(',').get(b+1))
        return (content.split("\n").get(a+1).split(',').get(b+1)).toFloat()
    }

    fun getPokemonStats(name:String):ArrayList<Int>
    {
        var returnStats = ArrayList<Int>()

        val resId = context.resources.getIdentifier("dex_renegade", "raw", context.packageName)
        val inputStream = context.resources.openRawResource(resId)
        val reader = inputStream.reader()
        val content = reader.readLines()

        for (line in content)
        {
            val stats = line.split('|')
            try{
                //println(line)
                if (stats[1].lowercase().contains(name.lowercase()))
                {
                    returnStats.add(stats[3].trim().toInt())  // Hp
                    returnStats.add(stats[4].trim().toInt())  // Atk
                    returnStats.add(stats[5].trim().toInt())  // Def
                    returnStats.add(stats[7].trim().toInt())  // SpAtk
                    returnStats.add(stats[8].trim().toInt())  // SpDef
                    returnStats.add(stats[6].trim().toInt())  // Sp
                    return returnStats
                }
            }catch (e:Exception){
                //println("uniqued"+e)
            }
        }

        reader.close()

        return returnStats
    }

    fun saveDex()
    {
        val filename = "pokedex.txt"

        var fileContents = ""
        fileContents += "uniqueId:"+dex.uniqueId.toString()+'\n'
        for (entry in dex.entries)
        {
            fileContents += "name:"+entry.name+",t1:"+entry.types.get(0)+','
            if (entry.types.size>1)
            {
               fileContents += "t2:"+entry.types.get(1)+','
            }
            fileContents += '\n'
        }
        //context.openFileOutput(filename, Context.MODE_PRIVATE).use {
        //    it.write(fileContents.toByteArray())
        //}
        val file = File(context.filesDir, filename)

        file.writeText(fileContents)
        println("wrote file")
    }

    fun loadDex()
    {
        var loadedContent = ""
        try {
            context.openFileInput("pokedex.txt").bufferedReader().useLines { lines ->
                loadedContent = lines.fold("") { some, text ->
                    "$some\n$text"
                }
            }

            println("loadedContent " + loadedContent)

            for (line in loadedContent.split('\n'))
            {
                if (line.contains("uniqueId:"))
                {
                    try {
                        dex.uniqueId = line.split("uniqueId:")[1].toInt()
                    }catch (e:Exception){
                        println("Could not convert " + line.split("uniqueId:")[1] + " to int, " + e)
                    }
                }
                else if (line.length>0) {
                    var typesArray = ArrayList<Int>()

                    //println(line.split("t1:"))
                    //println(line.split("t1:")[1])
                    //println(line.split("t1:")[1].split(','))
                    //println(line.split("t1:")[1].split(',')[0])
                    typesArray.add((line.split("t1:")[1].split(',')[0]).toInt())
                    if (line.contains("t2:")) {
                        typesArray.add((line.split("t2:")[1].split(',')[0]).toInt())
                    }
                    dex.entries.add(PokeDexEntry(line.split("name:")[1].split(',')[0], typesArray))
                }
            }
        } catch (e:Exception)
        {
            println("uniqueb "+e)
        }
    }


    suspend fun upload_dex()
    {
        var dex_entries_data = ArrayList<PokeDexEntryData>()
        for (entry in dex.entries)
        {
            dex_entries_data.add(PokeDexEntryData(
                name=entry.name,
                types=entry.types,
                hp=entry.hp,
                atk=entry.atk,
                def=entry.def,
                spatk=entry.spatk,
                spdef=entry.spdef,
                sp=entry.sp,
            ))
        }

        viewModelScope.launch {
            try{
                //println(SimpleData("TestString"))
                //dex.uniqueId = Math.floor(Math.random().toDouble()*100000000).toInt()
                val response = DEXApi.retrofitService.upload_pokedex(csrf_token, DexData(dex.uniqueId,dex_entries_data))
                //val response = DEXApi.retrofitService.upload_pokedex(csrf_token, SimpleData("TestString"))
                println("DEX UPLOAD RESPONSE: " + response)
                println(response.result.entries)
            }catch(e:Exception)
            {
                println("Error Uploading Dex: " + e)
            }
        }
    }

    fun get_token()
    {
        viewModelScope.launch {
            try{
                var response = DEXApi.retrofitService.get_csrf_token()
                csrf_token = response.csrf_token
            }catch (e:Exception){
               println("Error while getting csrf token:"+e)
            }
        }
    }

    suspend fun get_dex(newDexId:Int):PokeDexClass
    {
        findingDex = true
        var newDex = dex
        try{
            var response = DEXApi.retrofitService.get_dex(csrf_token, newDexId)
            println(response)
            var entriesFinal = ArrayList<PokeDexEntry>()
            for (entry in response.dexEntries)
            {
                println("Adding... " + entry)
                if (!dex.entries.map { entry -> entry.name }.contains(entry.name)) {
                    entriesFinal.add(
                        PokeDexEntry(
                            entry.name,
                            entry.types,
                            entry.hp,
                            entry.atk,
                            entry.def,
                            entry.spatk,
                            entry.spdef,
                            entry.sp
                        )
                    )
                    println(entriesFinal)
                }
            }
            for (entry in dex.entries)
            {
                entriesFinal.add(entry)
            }
            newDex = PokeDexClass(entriesFinal, response.dexId)
            println(newDex.entries)
            dex.entries = newDex.entries
            dex.uniqueId = newDex.uniqueId
            saveDex()

        }catch (e:Exception){
            println("Error while getting new dex: "+e)
        }
        findingDex = false
        return newDex
    }
}