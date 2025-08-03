package com.example.paldex.apiconsumption

import com.example.paldex.data.PokeDexEntry
import com.fasterxml.jackson.annotation.JsonIgnoreProperties

data class SimpleData(val test:String){
    constructor() : this("")
}

data class DexData(val id: Int, val entries: ArrayList<PokeDexEntryData>)
data class PokeDexEntryData(
    val name:String,
    val types:ArrayList<Int>,
    val hp:Int,
    val atk:Int,
    val def:Int,
    val spatk:Int,
    val spdef:Int,
    val sp:Int,
)
{
}
data class CsrfToken(val csrf_token: String)

//@JsonIgnoreProperties(ignoreUnknown=true)
data class UploadResponse(val result:DexData)

data class DexGetResponse(val result:DexEntriesAndId)
data class DexEntriesAndId(val dexEntries:ArrayList<PokeDexEntryData>, val dexId:Int)