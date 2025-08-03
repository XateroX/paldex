package com.example.paldex

import android.view.View
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Divider
import androidx.compose.material.TextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewModelScope
import com.example.paldex.data.AppViewModel
import com.example.paldex.data.PokeDexEntry
import kotlinx.coroutines.launch
import java.util.ArrayList
import kotlin.math.abs
import kotlin.math.max

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun HomeScreen(
    ViewModel:AppViewModel
)
{
    var addingPokemon by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp)
    )
    {
        var typeMatchupVisible        by remember { mutableStateOf(false) }
        var searchingPokemon          by remember { mutableStateOf(false) }
        var typeCalculator            by remember { mutableStateOf(false) }
        var dex_download_options_open by remember { mutableStateOf(false) }


        //Main Content
        Row()
        {
            // Type matchup column
            AnimatedVisibility(
                visible = typeMatchupVisible,
                modifier = Modifier
                    .weight(1f)) {
                Column(

                ) {
                    ViewModel.dex.typeList.forEachIndexed {
                        ind,typeString ->
                        var matchupInt = ViewModel.getTypeChart(ViewModel.selectedType, ind)
                        if (ViewModel.matchupPolarity == -1)
                        {
                            matchupInt = ViewModel.getTypeChart(ind, ViewModel.selectedType)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (matchupInt == 2.0f) Color.Black else if (matchupInt == 1.0f) Color.White else if (matchupInt == 0.0f) Color.Magenta else if (matchupInt == 0.5f) Color.Red else Color.Green)
                                .clickable {
                                    if (ViewModel.selectedType == ind) {
                                        ViewModel.matchupPolarity = ViewModel.matchupPolarity * -1
                                    } else {
                                        ViewModel.selectedType = ind
                                        ViewModel.matchupPolarity = 1
                                    }
                                }
                                //.border()
                        )
                        {
                            Image(
                                painter = painterResource(id = ViewModel.dex.getTypeIcon(ind)),
                                "",
                                modifier = Modifier
                                    //.padding(3.dp)
                                    .fillMaxSize()
                                    ,
                                contentScale = ContentScale.Fit
                            )
                        }

                    }
                }
            }

            // Pokedex Column
            Column(
                modifier = Modifier
                    .weight(9f)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(10f),
                ) {
                    var colorPolarity = 1
                    itemsIndexed(ViewModel.dex.allEntries()) { entryInd,dex_entry ->
                        if      (colorPolarity == 1){ colorPolarity = 0 }
                        else if (colorPolarity == 0){ colorPolarity = 1 }

                        PokemonCard(dex_entry, ViewModel, colorPolarity, entryInd)
                    }
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                )
                {
                    val scope = rememberCoroutineScope()
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(Color.White)
                            .border(3.dp, shape = RoundedCornerShape(5.dp), color = Color.Black)
                            .clickable {
                                addingPokemon = !addingPokemon
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+", fontSize = 50.sp, color = Color.Black, textAlign = TextAlign.Center)
                    }
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(Color.White)
                            .border(3.dp, shape = RoundedCornerShape(5.dp), color = Color.Black)
                            .clickable {
                                typeMatchupVisible = !typeMatchupVisible
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Types", fontSize = 30.sp, color = Color.Black, textAlign = TextAlign.Center)
                    }
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(Color.White)
                            .border(3.dp, shape = RoundedCornerShape(5.dp), color = Color.Black)
                            .clickable {
                                searchingPokemon = !searchingPokemon
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Search", fontSize = 25.sp, color = Color.Black, textAlign = TextAlign.Center)
                    }
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(Color.White)
                            .border(3.dp, shape = RoundedCornerShape(5.dp), color = Color.Black)
                            .clickable {
                                typeCalculator = !typeCalculator
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Calc", fontSize = 25.sp, color = Color.Black, textAlign = TextAlign.Center)
                    }
                    var lastIdUsed by remember { mutableStateOf("") }
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(Color.White)
                            .border(3.dp, shape = RoundedCornerShape(5.dp), color = Color.Black)
                            .clickable {
                                scope.launch {
                                    ViewModel.upload_dex()
                                    lastIdUsed = ViewModel.dex.uniqueId.toString()
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column()
                        {
                            Text(lastIdUsed, fontSize = 20.sp, color = Color.Black, textAlign = TextAlign.Center)
                            Text("DexUpload", fontSize = 25.sp, color = Color.Black, textAlign = TextAlign.Center)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(Color.White)
                            .border(3.dp, shape = RoundedCornerShape(5.dp), color = Color.Black)
                            .clickable {
                                dex_download_options_open = !dex_download_options_open
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("DexDownload", fontSize = 25.sp, color = Color.Black, textAlign = TextAlign.Center)
                    }
                }
            }
        }
        AnimatedVisibility(
            modifier = Modifier
                .fillMaxSize(0.75f)
                .background(Color.White)
                .border(5.dp, shape = RoundedCornerShape(5.dp), color = Color.Black),
            visible = addingPokemon
        )
        {
            Column(
                modifier = Modifier.fillMaxSize()
            )
            {
                var newPokemonName by remember { mutableStateOf("") }
                var newPokemonType1 by remember { mutableStateOf(-1) }
                var newPokemonType2 by remember { mutableStateOf(-1) }

                val keyboardController = LocalSoftwareKeyboardController.current

                TextField(
                    value = newPokemonName,
                    colors = TextFieldDefaults.textFieldColors(
                        textColor = Color.White,
                        backgroundColor = Color.Black,
                    ),
                    onValueChange = {
                        newPokemonName = it
                    },
                    keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            // Hide the keyboard when the user presses the "Done" button
                            keyboardController?.hide()
                        }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .weight(5f)
                )
                {
                    ViewModel.dex.typeList.forEachIndexed {
                        ind, typeString ->
                            Row(modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)){
                                var isClicked by remember { mutableStateOf(false) }
                                Box(
                                    modifier = Modifier
                                        .background(if (isClicked) Color.Black else Color.White)
                                        .border(3.dp, Color.Black)
                                        .size(50.dp)
                                        .clickable {
                                            if (isClicked == false) {
                                                if (newPokemonType1 == -1) {
                                                    newPokemonType1 = ind
                                                    isClicked = true
                                                } else if (newPokemonType2 == -1) {
                                                    newPokemonType2 = ind
                                                    isClicked = true
                                                }

                                            } else {
                                                if (newPokemonType1 == ind) {
                                                    newPokemonType1 = -1
                                                    isClicked = false
                                                } else if (newPokemonType2 == ind) {
                                                    newPokemonType2 = -1
                                                    isClicked = false
                                                }

                                            }

                                        }
                                )
                                {

                                }
                                Text(typeString, fontSize = 30.sp, color = ViewModel.dex.typeColorList.get(ind))
                            }
                    }
                }
                Box(
                    modifier = Modifier
                        .background(Color.White)
                        .height(50.dp)
                        .fillMaxWidth()
                        .weight(1f)
                        .border(3.dp, Color.Black)
                        .clickable {
                            var typeArray = arrayListOf<Int>()
                            if (newPokemonType1 != -1) {
                                typeArray.add(newPokemonType1)
                            }
                            if (newPokemonType2 != -1) {
                                typeArray.add(newPokemonType2)
                            }
                            ViewModel.dex.entries.add(PokeDexEntry(newPokemonName, typeArray))
                            addingPokemon = false

                            ViewModel.saveDex()
                            ViewModel.assignStatsToDex()
                        },
                    contentAlignment = Alignment.Center
                )
                {
                    Text("Add to Dex", color = Color.Black, fontSize = 15.sp, textAlign = TextAlign.Center)
                }

            }
        }
        AnimatedVisibility(
            modifier = Modifier
                .fillMaxWidth(1.0f)
                .fillMaxHeight(0.75f)
                .background(Color.White)
                .border(5.dp, shape = RoundedCornerShape(5.dp), color = Color.Black),
            visible = searchingPokemon
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            )
            {
                var searchPokemonName by remember { mutableStateOf("") }
                var filterPokemonType1 by remember { mutableStateOf(-1) }
                var filterPokemonType2 by remember { mutableStateOf(-1) }

                val keyboardController = LocalSoftwareKeyboardController.current

                TextField(
                    value = searchPokemonName,
                    colors = TextFieldDefaults.textFieldColors(
                        textColor = Color.White,
                        backgroundColor = Color.Black,
                    ),
                    onValueChange = {
                        searchPokemonName = it
                    },
                    keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            // Hide the keyboard when the user presses the "Done" button
                            keyboardController?.hide()
                        }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(2f)
                )
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .weight(1f)
                )
                {
                    ViewModel.dex.typeList.forEachIndexed {
                            ind, typeString ->
                        Row(modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)){
                            var isClicked by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .background(if (isClicked) ViewModel.dex.typeColorList.get(ind) else Color.White)
                                    .border(3.dp, Color.Black)
                                    .size(50.dp)
                                    .clickable {
                                        if (isClicked == false) {
                                            if (filterPokemonType1 == -1) {
                                                filterPokemonType1 = ind
                                                isClicked = true
                                            } else if (filterPokemonType2 == -1) {
                                                filterPokemonType2 = ind
                                                isClicked = true
                                            }

                                        } else {
                                            if (filterPokemonType1 == ind) {
                                                filterPokemonType1 = -1
                                                isClicked = false
                                            } else if (filterPokemonType2 == ind) {
                                                filterPokemonType2 = -1
                                                isClicked = false
                                            }

                                        }

                                    }
                            )
                            {

                            }
                            Text(typeString, fontSize = 30.sp, color = ViewModel.dex.typeColorList.get(ind))
                        }
                    }
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(10f)
                        .padding(10.dp),
                ) {
                    var colorPolarity = 1
                    itemsIndexed((ViewModel.dex.allEntries().sortedBy { entry -> ViewModel.dex.levenshteinDistance(entry.name,searchPokemonName) }).filter { entry -> if (filterPokemonType1==-1 && filterPokemonType2==-1) true else if ((filterPokemonType1!=-1 && filterPokemonType2==-1)||(filterPokemonType1==-1 && filterPokemonType2!=-1)) entry.types.contains(filterPokemonType1)||entry.types.contains(filterPokemonType2) else (entry.types.contains(filterPokemonType1) && entry.types.contains(filterPokemonType2)) }) { entryInd,dex_entry ->
                        if      (colorPolarity == 1){ colorPolarity = 0 }
                        else if (colorPolarity == 0){ colorPolarity = 1 }

                        PokemonCard(dex_entry, ViewModel, colorPolarity, entryInd)
                    }
                }

            }
        }
        AnimatedVisibility(
            modifier = Modifier
                .fillMaxHeight(0.8f)
                .fillMaxWidth()
                .background(Color.White)
                .border(5.dp, shape = RoundedCornerShape(5.dp), color = Color.Black),
            visible = typeCalculator
        ) {
            var moveTypeHistory by remember { mutableStateOf(ArrayList<Int>()) }
            var moveMultHistory by remember { mutableStateOf(ArrayList<Float>()) }

            var chosenMoveType by remember { mutableStateOf(-1) }
            var chosenMoveMult by remember { mutableStateOf(-1f) }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp)
            )
            {
                // Grid and history
                Row(
                    modifier = Modifier
                        .weight(9f)
                )
                {
                    Row(
                        modifier = Modifier
                            .weight(3f)
                            .padding(5.dp)
                    )
                    {
                        for (inda in 0..ViewModel.dex.typeList.size - 1) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            {
                                for (indb in 0..ViewModel.dex.typeList.size - 1) {
                                    var isPossibleType = true
                                    for (moveInd in 0..moveTypeHistory.size - 1) {
                                        val moveType = moveTypeHistory.get(moveInd)
                                        val moveMult = moveMultHistory.get(moveInd)

                                        if (ViewModel.getTypeChart(
                                                moveType,
                                                inda
                                            ) * ViewModel.getTypeChart(moveType, indb) != moveMult
                                        ) {
                                            isPossibleType = false
                                        }
                                    }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                            .border(
                                                2.dp,
                                                color = if (isPossibleType) Color.Black else Color.Transparent
                                            )
                                    )
                                    {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxWidth()
                                                //.border(2.dp, color = if (isPossibleType) Color.Black else Color.Transparent)
                                                .background(
                                                    if (isPossibleType) ViewModel.dex.typeColorList.get(
                                                        inda
                                                    ) else Color.Transparent
                                                )
                                        )
                                        {

                                        }
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxWidth()
                                                //.border(2.dp, color = if (isPossibleType) Color.Black else Color.Transparent)
                                                .background(
                                                    if (isPossibleType) ViewModel.dex.typeColorList.get(
                                                        indb
                                                    ) else Color.Transparent
                                                )
                                        )
                                        {

                                        }

                                    }
                                }
                            }
                        }
                    }

                    // History bar
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(5.dp)
                    )
                    {
                        Column(
                            modifier = Modifier
                                .weight(9f)
                                .fillMaxWidth()
                                .clickable {
                                    if (chosenMoveType != -1 && chosenMoveMult != -1f) {
                                        moveTypeHistory.add(chosenMoveType)
                                        moveMultHistory.add(chosenMoveMult)

                                        chosenMoveType = -1
                                        chosenMoveMult = -1f
                                    }
                                }
                                .border(1.dp, color = Color.Black)
                        )
                        {
                            moveTypeHistory.forEachIndexed {
                                ind,type ->
                                Text(ViewModel.dex.typeList.get(type).toString() + " used, got " + moveMultHistory.get(ind).toString())
                            }
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clickable {
                                    moveTypeHistory = ArrayList<Int>()
                                    moveMultHistory = ArrayList<Float>()
                                }
                                .border(1.dp, color = Color.Black)
                        )
                        {
                            Text("Reset")
                        }

                    }
                }

                // Bottom type bar
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                )
                {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .border(2.dp, color = Color.Black)
                            .background(if (chosenMoveMult == 0f) Color.DarkGray else Color.White)
                            .clickable {
                                chosenMoveMult = 0f
                            },
                        contentAlignment = Alignment.Center
                    )
                    {
                        Text("No Effect", fontSize = 20.sp, color = Color.Black, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .border(2.dp, color = Color.Black)
                            .background(if (chosenMoveMult == 0.5f) Color.DarkGray else Color.White)
                            .clickable {
                                chosenMoveMult = 0.5f
                            },
                        contentAlignment = Alignment.Center
                    )
                    {
                        Text("Not Very Effective", fontSize = 20.sp, color = Color.Black, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .border(2.dp, color = Color.Black)
                            .background(if (chosenMoveMult == 1f) Color.DarkGray else Color.White)
                            .clickable {
                                chosenMoveMult = 1f
                            },
                        contentAlignment = Alignment.Center
                    )
                    {
                        Text("No Comment", fontSize = 20.sp, color = Color.Black, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .border(2.dp, color = Color.Black)
                            .background(if (chosenMoveMult == 2f) Color.DarkGray else Color.White)
                            .clickable {
                                chosenMoveMult = 2f
                            },
                        contentAlignment = Alignment.Center
                    )
                    {
                        Text("Super Effective", fontSize = 20.sp, color = Color.Black, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                    }
                }

                // Bottom type bar
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                )
                {
                    ViewModel.dex.typeList.forEachIndexed {
                            ind, typeString ->
                        Row(modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp))
                        {
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (chosenMoveType == ind) ViewModel.dex.typeColorList.get(
                                            ind
                                        ) else Color.White
                                    )
                                    .border(3.dp, Color.Black)
                                    .size(50.dp)
                                    .clickable {
                                        chosenMoveType = ind
                                    }
                            )
                            {

                            }
                            Text(typeString, fontSize = 30.sp, color = ViewModel.dex.typeColorList.get(ind))
                        }
                    }
                }

            }
        }
        AnimatedVisibility(
            modifier = Modifier
                .fillMaxHeight(0.8f)
                .fillMaxWidth()
                .background(Color.White)
                .border(5.dp, shape = RoundedCornerShape(5.dp), color = Color.Black),
            visible = dex_download_options_open
        ) {

            var newDexName by remember { mutableStateOf("") }
            var newDexId by remember { mutableStateOf("00000000") }

            Column(modifier = Modifier
                .fillMaxHeight()) {
                val keyboardController = LocalSoftwareKeyboardController.current

                TextField(
                    value = newDexName,
                    colors = TextFieldDefaults.textFieldColors(
                        textColor = Color.White,
                        backgroundColor = Color.Black,
                    ),
                    onValueChange = {
                        newDexName = it
                    },
                    keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            // Hide the keyboard when the user presses the "Done" button
                            keyboardController?.hide()
                        }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )

                TextField(
                    value = newDexId.toString(),
                    colors = TextFieldDefaults.textFieldColors(
                        textColor = Color.White,
                        backgroundColor = Color.Black,
                    ),
                    onValueChange = {
                        newDexId = it
                    },
                    keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            // Hide the keyboard when the user presses the "Done" button
                            keyboardController?.hide()
                        }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                Box(
                    modifier = Modifier
                        .background(Color.White)
                        .height(50.dp)
                        .fillMaxWidth()
                        .weight(1f)
                        .border(3.dp, Color.Black)
                        .clickable {
                            ViewModel.viewModelScope.launch {
                                ViewModel.dex = ViewModel.get_dex(newDexId.toInt())
                            }
                        },
                    contentAlignment = Alignment.Center
                )
                {
                    Text("Add Dex", color = Color.Black, fontSize = 15.sp, textAlign = TextAlign.Center)
                }

            }
        }

        var smallMode by remember { mutableStateOf(false) }
        AnimatedVisibility(visible = ViewModel.dex.pokemonComparrisonList.size > 0,
            modifier = Modifier
                .fillMaxHeight(if (smallMode) 0.1f else 0.5f)
                .offset(y = 50.dp)
                .background(Color.White)
                .border(5.dp, shape = RoundedCornerShape(5.dp), color = Color.Black),
            )
        {
            Column(
                modifier = Modifier
                    .pointerInput(key1 = Unit)
                    {
                        detectTapGestures(
                            onTap = {
                                smallMode = !smallMode
                            },
                            onLongPress = {
                                ViewModel.dex.pokemonComparrisonList.removeAll(ViewModel.dex.pokemonComparrisonList)
                            }
                        )
                    }

            )
            {
                if (ViewModel.dex.pokemonComparrisonList.size>0)
                {
                    var base_pokemon = ViewModel.dex.pokemonComparrisonList.get(0)
                    var base_pokemon_entry = ViewModel.dex.getEntryByName(base_pokemon)
                    Text("VS " + base_pokemon, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    Row()
                    {
                        for (pokemonInd in 1..ViewModel.dex.pokemonComparrisonList.size - 1) {
                            var pokemon_entry = ViewModel.dex.pokemonComparrisonList.get(pokemonInd)
                            var pokemon_entry_entry = ViewModel.dex.getEntryByName(pokemon_entry)

                            drawStatComparrison(base_pokemon_entry, pokemon_entry_entry)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PokemonCard(dex_entry:PokeDexEntry, ViewModel: AppViewModel, colorPolarity:Int, entryInd:Int)
{
    var opened by remember { mutableStateOf(false) }
    var inComparrisonList by remember { mutableStateOf(ViewModel.dex.pokemonComparrisonList.contains(dex_entry.name)) }
    val cardHeight by animateFloatAsState(
        targetValue = if (opened) 150f else 100f
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(cardHeight.dp)
            //.padding(horizontal = 0.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (colorPolarity == 1) Color.LightGray else Color(0xFFECECEC))
            .border(5.dp, color = if (inComparrisonList) Color.Red else Color.Transparent)
    )
    {
        // Name and stats
        Column(
            modifier = Modifier
                .weight(2f)
                .fillMaxHeight()
                .pointerInput(key1 = Unit) {
                    detectTapGestures(
                        onTap = {
                            opened = !opened
                        },
                        onLongPress = {
                            if (ViewModel.dex.pokemonComparrisonList.contains(dex_entry.name)) {
                                ViewModel.dex.pokemonComparrisonList.remove(dex_entry.name)
                                inComparrisonList = false
                            } else if (ViewModel.dex.pokemonComparrisonList.size < 4) {
                                ViewModel.dex.pokemonComparrisonList.add(dex_entry.name)
                                inComparrisonList = true
                            }
                        },
                    )
                }
                .padding(5.dp),
            //contentAlignment = Alignment.TopStart
        )
        {
            Text(dex_entry.name, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            AnimatedVisibility(
                visible = opened,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
            )
            {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                )
                {
                    val statModifier = Modifier
                        .weight(1f)
                        .padding(1.dp)
                    Column(modifier = statModifier)
                    {
                        Text("HP", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                        Text(dex_entry.hp.toString(), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(3f))
                    }
                    Column(modifier = statModifier)
                    {
                        Text("ATK", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                        Text(dex_entry.atk.toString(), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(3f))
                    }
                    Column(modifier = statModifier)
                    {
                        Text("DEF", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                        Text(dex_entry.def.toString(), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(3f))
                    }
                    Column(modifier = statModifier)
                    {
                        Text("SPATK", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                        Text(dex_entry.spatk.toString(), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(3f))
                    }
                    Column(modifier = statModifier)
                    {
                        Text("SPDEF", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                        Text(dex_entry.spdef.toString(), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(3f))
                    }
                    Column(modifier = statModifier)
                    {
                        Text("SP", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                        Text(dex_entry.sp.toString(), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(3f))
                    }
                }
            }
        }

        // Types and buttons
        Column(
            modifier = Modifier
                .weight(1.30f)
                .fillMaxHeight()
        )
        {
            Column(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .weight(3f)
            )
            {
                dex_entry.types.forEach {
                    type_ind ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ViewModel.dex.typeColorList.get(type_ind))
                            ,
                        contentAlignment = Alignment.Center
                    ){
                        Text(ViewModel.dex.typeList.get(type_ind), fontSize = 30.sp, color = Color.White, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                    }
                }
            }
            AnimatedVisibility(
                visible = opened,
                modifier = Modifier
                    .weight(1f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                )
                {
                    var delConfirmation by remember { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Red)
                            .clickable {
                                if (!delConfirmation) {
                                    delConfirmation = true
                                } else {
                                    ViewModel.dex.entries.removeAt(entryInd)
                                    opened = false
                                    ViewModel.saveDex()
                                }

                            },
                        contentAlignment = Alignment.Center
                    )
                    {
                        Text(if (!delConfirmation) "Del" else "Sure?", fontSize = 20.sp, color = Color.White, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    )
                    {
                        Text("...", fontSize = 25.sp, color = Color.Black, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                    }
                }
            }
        }

    }
}

@Composable
fun drawStatComparrison(base_pokemon:PokeDexEntry, pokemon_entry:PokeDexEntry)
{
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(100.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    )
    {
        Text(pokemon_entry.name, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)

        val statModifier = Modifier
            .fillMaxWidth()
            .weight(1f)

        var statDifferential = pokemon_entry.hp-base_pokemon.hp
        var ratio = max((abs(statDifferential) / max(base_pokemon.hp,pokemon_entry.hp).toFloat()),0.001f)
        statBars(statDifferential,ratio,statModifier)

        statDifferential = pokemon_entry.atk-base_pokemon.atk
        ratio = max((abs(statDifferential) / max(base_pokemon.atk,pokemon_entry.atk).toFloat()),0.001f)
        statBars(statDifferential,ratio,statModifier)

        statDifferential = pokemon_entry.def-base_pokemon.def
        ratio = max((abs(statDifferential) / max(base_pokemon.def,pokemon_entry.def).toFloat()),0.001f)
        statBars(statDifferential,ratio,statModifier)

        statDifferential = pokemon_entry.spatk-base_pokemon.spatk
        ratio = max((abs(statDifferential) / max(base_pokemon.spatk,pokemon_entry.spatk).toFloat()),0.001f)
        statBars(statDifferential,ratio,statModifier)

        statDifferential = pokemon_entry.spdef-base_pokemon.spdef
        ratio = max((abs(statDifferential) / max(base_pokemon.spdef,pokemon_entry.spdef).toFloat()),0.001f)
        statBars(statDifferential,ratio,statModifier)

        statDifferential = pokemon_entry.sp-base_pokemon.sp
        ratio = max((abs(statDifferential) / max(base_pokemon.sp,pokemon_entry.sp).toFloat()),0.001f)
        statBars(statDifferential,ratio,statModifier)
    }
}

@Composable
fun statBars(statDifferential:Int, ratio:Float, statModifier:Modifier)
{
    Row(
        modifier = statModifier
    )
    {
        //Red (-) side
        Box(
            modifier = Modifier
                .weight(if (statDifferential > 0) 1f else (1 - ratio))
                .fillMaxHeight()
                .background(Color.Transparent),
            contentAlignment = Alignment.CenterEnd
        )
        {

            if (statDifferential < 0) {Text(statDifferential.toString(), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)}
        }
        Box(
            modifier = Modifier
                .weight(if (statDifferential > 0) 0.001f else ratio)
                .fillMaxHeight()
                .background(Color.Red)
        )
        {

        }

        //Green (+) side
        Box(
            modifier = Modifier
                .weight(if (statDifferential < 0) 0.001f else ratio)
                .fillMaxHeight()
                .background(Color.Green)
        )
        {

        }
        Box(
            modifier = Modifier
                .weight(if (statDifferential < 0) 1f else (1 - ratio))
                .fillMaxHeight()
                .background(Color.Transparent),
            contentAlignment = Alignment.CenterStart
        )
        {
            if (statDifferential > 0) {Text(statDifferential.toString(), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)}

        }
    }
}