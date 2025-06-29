package com.example.madeinburundi.ui.app.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madeinburundi.R
import com.example.madeinburundi.data.AuthRepo
import com.example.madeinburundi.data.UserRegister
//import com.example.madeinburundi.model.auth.AuthRepository
//import com.example.madeinburundi.model.auth.LoginRequest
//import com.example.madeinburundi.ui.theme.blueVt
import com.example.madeinburundi.ui.app.components.*
import com.example.madeinburundi.ui.theme.GreenMIB
import kotlinx.coroutines.launch


@Composable
fun AuthScreen(modifier: Modifier, onBackClick: ()->Unit, onLogin: ()->Unit) {
	var isLogin by rememberSaveable { mutableStateOf(true) }
	var fullName by rememberSaveable { mutableStateOf("") }
	var phone by rememberSaveable { mutableStateOf("") }
	var address by rememberSaveable { mutableStateOf("")}
	var password by rememberSaveable { mutableStateOf("") }
	var passwordVisible by rememberSaveable { mutableStateOf(false) }
	var sapor by rememberSaveable { mutableStateOf(false) }
	var resText by rememberSaveable { mutableStateOf("") }
	var isLoading by rememberSaveable { mutableStateOf(false) }
	val coroutineScope = rememberCoroutineScope()
	val context = LocalContext.current
	
	Column(
		modifier = Modifier
			.fillMaxSize()
			.padding(0.dp)
			.background(Color.White)
			.verticalScroll(rememberScrollState()),
		verticalArrangement = Arrangement.Top,
		horizontalAlignment = Alignment.CenterHorizontally
	) {
		Spacer(modifier = Modifier.height(48.dp))
		Image(
			painter = painterResource(id = R.drawable.logo),
			contentDescription = "DUN",
			modifier = Modifier.size(96.dp),
			contentScale = ContentScale.Fit
		)
		Spacer(modifier = Modifier.height(16.dp))
		Text(
			text = if (isLogin) "Connexion" else "Enregistrement",
			style = TextStyle(
				fontSize = 24.sp,
				fontWeight = FontWeight.Bold,
				color = GreenMIB
			)
		)
		Spacer(modifier = Modifier.height(8.dp))
		SmallText(text = resText, color = if(sapor) Color.Red else GreenMIB)
		Column(
			modifier = modifier
				.fillMaxWidth()
				.padding(vertical = 16.dp, horizontal = 24.dp),
			verticalArrangement = Arrangement.spacedBy(16.dp)
		){
			if(!isLogin) {
				ProfileTextField(
					value = fullName,
					onValueChange = { fullName = it },
					label = "Nom complet",
					leadingIconVector = Icons.Filled.Person,
					keyboardType = KeyboardType.Text,
					imeAction = ImeAction.Next
				)
			}
			ProfileTextField(
				value = phone,
				onValueChange = { phone = it },
				label = "Numéro de téléphone",
				leadingIconVector = Icons.Filled.Call,
				keyboardType = KeyboardType.Phone,
				imeAction = ImeAction.Next
			)
			if(!isLogin){
				ProfileTextField(
					value = address,
					onValueChange = { address = it },
					label = "Adresse",
					leadingIconVector = Icons.Filled.LocationOn,
					keyboardType = KeyboardType.Text,
					imeAction = ImeAction.Next
				)
			}
			ProfileTextField(
				value = password,
				onValueChange = { password = it },
				label = "Mot de passe",
				leadingIconVector = Icons.Filled.Lock,
				visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
				trailingIcon = {
					val description = if (passwordVisible) "Hide password" else "Show password"
					IconButton(onClick = { passwordVisible = !passwordVisible }) {
						Icon(painter = if (passwordVisible) painterResource(R.drawable.visibility_off) else painterResource(R.drawable.visibility), description)
					}
				},
				keyboardType = KeyboardType.Password,
				imeAction = ImeAction.Done,
				isSensitive = true,
				placeholderText = "Entrer votre mot depasse"
			)
		}
		if(!isLogin){
			Row(
				modifier = Modifier.fillMaxWidth()
					.padding(vertical = 0.dp),
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.End
			){
				TextButton(onClick = {}){
					Text(text = "Mot de passe oublié ?")
				}
			}
		}
		Spacer(modifier = Modifier.height(16.dp))
		Button(
			onClick = { if(isLogin) {
				isLoading = true
				coroutineScope.launch {
					try {
						val data = AuthRepo.loginUser(phone, password)
						val access = data.access
						val refresh = data.refresh
						if(access.isNotEmpty() && refresh.isNotEmpty()) {
							resText = "Connexion réussie"
						}else{
							resText = "Erreur de connexion"
						}
					}catch(e: Exception) {
						Toast.makeText(context, "Erreur:${e.message}", Toast.LENGTH_SHORT).show()
					}finally{
						isLoading = false
					}
				}
			}else{
				isLoading = true
				coroutineScope.launch {
					try {
						val  success = AuthRepo.registerUser(fullName, phone, password)
						if(success) {
							resText = "Compte crée avec succes"
						}else {
							resText = "Une erreur est survenue."
						}
					}catch(e:Exception) {
						resText = "Une erreur est survenue"
					}finally {
						fullName = ""
						phone = ""
						password = ""
						isLoading = false
					}
				}
				
			} },
			modifier = Modifier
				.fillMaxWidth()
				.padding(horizontal = 24.dp),
			//shape = RoundedCornerShape(2.dp)
		){
			if(isLoading) {
				Text(text = "En cours ...")
			}else{
				Text(text = if(isLogin) "Connexion" else "Créer un compte")
			}
		}
		Spacer(modifier = Modifier.height(8.dp))
		Row(
			modifier = Modifier.fillMaxWidth(),
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.Center
		){
			Text(text = if (isLogin) "Vous n'avez pas de compte ? " else "Créez-en un ? ")
			TextButton(onClick = { isLogin = !isLogin}){
				Text(text = if(isLogin) "Crez un compte" else "Connectez-vous")
			}
		}
	}
}