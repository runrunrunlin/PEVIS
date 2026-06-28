package com.example.pevis

import android.os.Bundle
import android.app.Dialog
import android.widget.SeekBar
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import android.app.DatePickerDialog
import android.widget.TextView
import android.content.Intent
import android.net.Uri
import android.widget.Button
import android.widget.ImageView
import java.util.*
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import android.app.Activity
import android.content.pm.PackageManager
import android.Manifest
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import android.util.Log

class AddPet : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var pickImageLauncher: ActivityResultLauncher<Intent>
    private fun checkStoragePermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE),
                100
            )
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.add_pet)

        val textViewBirthday: TextView = findViewById(R.id.textViewBirthday)
        val calendar = Calendar.getInstance()
        val editTextName = findViewById<EditText>(R.id.editTextName)
        val editTextBreed = findViewById<EditText>(R.id.editTextBreed)
        val textViewWeight = findViewById<TextView>(R.id.textViewWeight)
        val editTextOwner = findViewById<EditText>(R.id.editTextOwner)
        val radioButtonMale = findViewById<RadioButton>(R.id.radioButtonMale)
        val radioButtonFemale = findViewById<RadioButton>(R.id.radioButtonFemale)
        val buttonAddPet = findViewById<Button>(R.id.buttonAddPet)
        val db = FirebaseFirestore.getInstance()
        val backButton = findViewById<ImageButton>(R.id.backButton)

        // 返回到上一个界面
        backButton.setOnClickListener {
            finish()
        }

        // 点击可选择生日日期
        textViewBirthday.setOnClickListener {
            // 获取当前日期
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(this, R.style.CustomDatePickerDialogTheme, { _, selectedYear, selectedMonth, selectedDay ->
                val formattedDate = "${selectedYear}-${selectedMonth + 1}-${selectedDay}"
                textViewBirthday.text = formattedDate
            }, year, month, day)

            datePickerDialog.show()
        }
        // 设置体重选择
        textViewWeight.setOnClickListener {
            // 弹出体重选择器
            val dialog = Dialog(this)
            dialog.setContentView(R.layout.dialog_weight_picker)
            dialog.setCancelable(true)

            val seekBar = dialog.findViewById<SeekBar>(R.id.seekBarWeight)
            val textViewSelectedWeight = dialog.findViewById<TextView>(R.id.textViewSelectedWeight)
            val buttonConfirm = dialog.findViewById<Button>(R.id.buttonConfirmWeight)

            seekBar.max = 1000 //
            seekBar.progress = 500
            textViewSelectedWeight.text = String.format(Locale.getDefault(), "%.2f kg", 50.00)

            seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    val weight = progress / 10.0
                    textViewSelectedWeight.text = String.format(Locale.getDefault(), "%.2f kg", weight)
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })

            // 确认按钮
            buttonConfirm.setOnClickListener {
                val weight = seekBar.progress / 10.0
                textViewWeight.text = String.format(Locale.getDefault(), "%.2f kg", weight)
                dialog.dismiss()
            }

            dialog.show()
        }
        // 照片
        checkStoragePermission()
        pickImageLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val imageUri: Uri? = result.data?.data
                val imageViewPetPhoto = findViewById<ImageView>(R.id.imageViewPetPhoto)
                imageViewPetPhoto.setImageURI(imageUri) // 显示选中的图片
            }
        }

        // 设置上传按钮的点击事件
        val buttonUploadPhoto = findViewById<Button>(R.id.buttonUploadPhoto)
        buttonUploadPhoto.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            pickImageLauncher.launch(intent)
        }

        // add pet information
        buttonAddPet.setOnClickListener {
            val petName = editTextName.text.toString().trim()
            val petBreed = editTextBreed.text.toString().trim()
            val petWeight = textViewWeight.text.toString().replace(" kg", "").toDoubleOrNull()
            val ownerName = editTextOwner.text.toString().trim()
            val birthday = textViewBirthday.text.toString().trim()
            val gender = when {
                radioButtonMale.isChecked -> "male"
                radioButtonFemale.isChecked -> "female"
                else -> null
            }

            if (petName.isEmpty() || petBreed.isEmpty() || petWeight == null || ownerName.isEmpty() || birthday.isEmpty() || gender == null) {
                Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val petData = hashMapOf(
                "name" to petName,
                "breed" to petBreed,
                "weight" to petWeight,
                "owner" to ownerName,
                "birthday" to birthday,
                "gender" to gender
            )

            db.collection("PET")
                .add(petData)
                .addOnSuccessListener { documentReference ->
                    Log.d("Firestore", "DocumentSnapshot added with ID: ${documentReference.id}")
                    Toast.makeText(this, "Pet added successfully!", Toast.LENGTH_SHORT).show()
                    finish() // 关闭页面
                }
                .addOnFailureListener { e ->
                    Log.w("Firestore", "Error adding document", e)
                    Toast.makeText(this, "Failed to add pet: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }


    }
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            // 权限已授予，可以继续操作
            Toast.makeText(this, "Permission granted!", Toast.LENGTH_SHORT).show()
        } else {
            // 权限被拒绝
            Toast.makeText(this, "Permission denied!", Toast.LENGTH_SHORT).show()
        }
    }

}
