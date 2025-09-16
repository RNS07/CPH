package ati.limited.cph.activity.login

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ContentValues.TAG
import android.graphics.*
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.text.TextUtils
import android.text.util.Linkify
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import ati.limited.cph.R
import ati.limited.cph.databinding.DialogFragmentSignupBinding
import ati.limited.cph.model.UserRegister
import ati.limited.cph.utils.ExtraUtils
import ati.limited.cph.utils.PrefUtils
import com.dil.sr.utils.DateTimeUtils
import com.github.drjacky.imagepicker.ImagePicker
import com.google.android.material.snackbar.BaseTransientBottomBar
import com.google.android.material.snackbar.Snackbar
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

class DialogFragmentSignUp: DialogFragment() {

    private lateinit var binding: DialogFragmentSignupBinding
    private lateinit var recognizer: TextRecognizer

    private lateinit var regViewModel : LoginViewModel

    private var savedBitmapFront: Bitmap? = null
    private var savedBitmapBack: Bitmap? = null

    private var selectedNidFront = 0
    private var selectedNidBack = 0
    private var selectedNidBoth = 0

    private var nidNo = ""
    private var nidFrontText = ""
    private var nidBackText = ""

    private val SAVED_FRONT_TEXT_TAG = "SavedFrontText"
    private val SAVED_BACK_TEXT_TAG = "SavedBackText"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.FullScreenDialog)
        regViewModel = ViewModelProvider(this)[LoginViewModel::class.java]
        if (savedInstanceState != null) {
            val savedFrontText = savedInstanceState.getString(SAVED_FRONT_TEXT_TAG)
            binding.apply {
                if (isTextValid(savedFrontText)) {
                    tvFrontImageText.text = savedInstanceState.getString(SAVED_FRONT_TEXT_TAG)
                }
                if (savedBitmapFront != null) {
                    ivNidFrontImage.visibility = View.VISIBLE
                    ivNidFrontImage.setImageBitmap(savedBitmapFront)
                    /*nxtBtnNidBack.visibility = View.VISIBLE
                    btnSubmitFront.visibility = View.VISIBLE
                    Log.d(TAG, "onCreate: savedBitmapFront $savedBitmapFront")*/
                }
            }

            val savedBackText = savedInstanceState.getString(SAVED_BACK_TEXT_TAG)
            binding.apply {
                if (isTextValid(savedBackText)) {
                    tvBackImageText.text = savedInstanceState.getString(SAVED_BACK_TEXT_TAG)
                }
                if (savedBitmapBack != null) {
                    ivNidBackImage.visibility = View.VISIBLE
                    ivNidBackImage.setImageBitmap(savedBitmapBack)
                }
            }
        }

        //recognizer = TextRecognition.getClient()
        recognizer = TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build())

    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        //val ViewModel = ViewModelProvider(this)[LoginViewModel::class.java]

        binding = DialogFragmentSignupBinding.inflate(inflater, container, false)

        binding.apply {

            btnSignUp.setBackgroundColor(ContextCompat.getColor(root.context, R.color.green))

            btnLogIn.setBackgroundColor(ContextCompat.getColor(root.context, R.color.baseColor))

            btnClose.setOnClickListener {
                dismiss()
            }

            btnLogIn.setOnClickListener {
                dismiss()
            }

            /*btnCalender.setOnClickListener {
                val dialog = DialogPickDob()
                dialog.show(parentFragmentManager, "")
            }*/

            //Step - 1
            btnPickNidFront.setOnClickListener {
                openCameraIntentNidFront()
                frontExtra.visibility = View.GONE
            }

            nxtBtnStepOne.setOnClickListener {
                submitNidFront()
            }
            btnSubmitNidFront.setOnClickListener {
                submitNidFront()
            }

            //Step - 2
            btnPickNidBack.setOnClickListener {
                openCameraIntentNidBack()
                backExtra.visibility = View.GONE
            }
            bckBtnStepTwo.setOnClickListener {
                stepOneNidFront.visibility = View.VISIBLE
                stepTwoNidBack.visibility = View.GONE
                stepThreeGetInfo.visibility = View.GONE
                stepFourInfoEntry.visibility = View.GONE
            }
            nxtBtnStepTwo.setOnClickListener {
                submitNidBack()
            }

            btnSubmitNidBack.setOnClickListener {
                submitNidBack()
            }

            //Step - 3
            btnCalender.setOnClickListener{
                DateTimeUtils.datePicker(
                    requireActivity(),
                    DateTimeUtils.RestrictionType.DAY,
                    -1,
                    0,
                    object : DateTimeUtils.DateTimeListener {
                        override fun onDateTimeSet(time: String?, date: String?) {
                            val selectedDt = DateTimeUtils.changeDateFormatAsStr(
                                date,
                                "dd-MM-yyyy",
                                "dd-MMM-yyyy"
                            )
                            tvDateOfBirth.text = selectedDt
                        }
                    })
            }
            bckBtnStepThree.setOnClickListener {
                stepOneNidFront.visibility = View.GONE
                stepTwoNidBack.visibility = View.VISIBLE
                stepThreeGetInfo.visibility = View.GONE
                stepFourInfoEntry.visibility = View.GONE
            }
            nxtBtnStepThree.setOnClickListener {
                validationAutoFill()
            }
            btnConfirmAutoFillInfo.setOnClickListener {
                validationAutoFill()
            }
            //Step - 4
            bckBtnStepFour.setOnClickListener {
                stepOneNidFront.visibility = View.GONE
                stepTwoNidBack.visibility = View.GONE
                stepThreeGetInfo.visibility = View.VISIBLE
                stepFourInfoEntry.visibility = View.GONE
            }
            nxtBtnStepFour.setOnClickListener {
                validationDataEntry()
            }
            btnSignUp.setOnClickListener {
                validationDataEntry()
            }
        }

        return binding.root
    }

    private fun submitNidFront() {
        //savedBitmapFront = binding.ivNidFrontImage.drawable?.toBitmap()//originalFrontImage2Text
        savedBitmapFront = binding.ivModifiedFrontImage.drawable?.toBitmap()//modifiedFrontImage2Text
        if (savedBitmapFront != null) {
            runTextRecognitionCheckFront(savedBitmapFront!!)
            runTextRecognitionDetectInfoFront(savedBitmapFront!!)
        } else {
            showToast(getString(R.string.front_image_not_found))
        }
    }

    private fun submitNidBack() {
        //savedBitmapBack = binding.ivNidBackImage.drawable?.toBitmap()//originalBackImage2Text
        savedBitmapBack = binding.ivModifiedBackImage.drawable?.toBitmap()//modifiedBackImage2Text

        if (savedBitmapBack == null) {
            showToast(getString(R.string.back_image_not_found))
        } else {
            runTextRecognitionCheckBack(savedBitmapBack!!)
            runTextRecognitionDetectInfoBack(savedBitmapBack!!)
        }
        runTextRecognitionDetectInfoFront(savedBitmapFront!!)
    }

    //Camera - Start:
    //Front
    private fun openCameraIntentNidFront() {
        ImagePicker.with(requireActivity())
            .maxResultSize(512, 512, true)
            .createIntentFromDialog {
                cameraLauncherF.launch(it)
            }
    }
    private var file1 : File? = null
    private var cameraLauncherF =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult())
        { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data
                if (data != null) {
                    val uri = data.data
                    if (uri != null) {
                        file1 = convertUriToFile(uri)
                        val bitmap = getUriToBitmap(uri)
                        if (bitmap != null) {
                            setImgDrawable(bitmap)
                            toGrayScale(bitmap)
                            //toWhiteScale(bitmap)
                            setImageURI(uri)
                        }
                    }
                }
            }
        }

    private fun convertUriToFile(uri : Uri) : File {
        val inputStream: InputStream? = requireActivity().contentResolver.openInputStream(uri)
        val file = File("${requireActivity().cacheDir}/textRecognition.jpg")
        if(inputStream != null){
            FileOutputStream(file, false).use { outputStream ->
                var read: Int
                val bytes = ByteArray(DEFAULT_BUFFER_SIZE)
                while (inputStream.read(bytes).also { read = it } != -1) {
                    outputStream.write(bytes, 0, read)
                }
            }
        }
        return file
    }

    private fun getUriToBitmap(uri: Uri): Bitmap? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(requireActivity().contentResolver, uri)
            ImageDecoder.decodeBitmap(source)
        } else {
            MediaStore.Images.Media.getBitmap(requireActivity().contentResolver, uri)
        }
    }

    private fun setImgDrawable(bitmap: Bitmap) {
        binding.ivNidFrontImage.setImageBitmap(bitmap)
    }

    private fun setImageURI(uri: Uri) {
        binding.ivNidFrontImage.apply {
            visibility = View.VISIBLE
            setImageURI(uri)
        }
    }

    //Back
    private fun openCameraIntentNidBack() {
        ImagePicker.with(requireActivity())
            .maxResultSize(512, 512, true)
            .createIntentFromDialog {
                cameraLauncherB.launch(it)
            }
    }
    private var file2 : File? = null
    private var cameraLauncherB =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult())
        { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data
                if (data != null) {
                    val uri = data.data
                    if (uri != null) {
                        file2 = convertUriToFileB(uri)
                        val bitmap = getUriToBitmapB(uri)
                        if (bitmap != null) {
                            setImgDrawableB(bitmap)
                            toGrayScaleBack(bitmap)
                            //toWhiteScaleBack(bitmap)
                            setImageURIBack(uri)
                        }
                    }
                }
            }
        }

    private fun convertUriToFileB(uri : Uri) : File {
        val inputStream: InputStream? = requireActivity().contentResolver.openInputStream(uri)
        val file = File("${requireActivity().cacheDir}/textRecognitionBack.jpg")
        if(inputStream != null){
            FileOutputStream(file, false).use { outputStream ->
                var read: Int
                val bytes = ByteArray(DEFAULT_BUFFER_SIZE)
                while (inputStream.read(bytes).also { read = it } != -1) {
                    outputStream.write(bytes, 0, read)
                }
            }
        }
        return file
    }

    private fun getUriToBitmapB(uri: Uri): Bitmap? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(requireActivity().contentResolver, uri)
            ImageDecoder.decodeBitmap(source)
        } else {
            MediaStore.Images.Media.getBitmap(requireActivity().contentResolver, uri)
        }
    }

    private fun setImgDrawableB(bitmap: Bitmap) {
        binding.ivNidBackImage.setImageBitmap(bitmap)
    }

    private fun setImageURIBack(uri: Uri) {
        binding.ivNidBackImage.apply {
            visibility = View.VISIBLE
            //setImageURIBack(uri)
        }
    }
    //Camera - End.

    //Image Processing to recognise more accurate text - Start:
    //toGrayScale
    private fun toGrayScale(original: Bitmap): Bitmap {
        val bmp = original.copy(Bitmap.Config.ARGB_8888, true)
        val bmpGrayscale = Bitmap.createBitmap(bmp.width, bmp.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmpGrayscale)
        val paint = Paint()
        val colorMatrix = ColorMatrix()
        colorMatrix.setSaturation(0f)
        val colorMatrixFilter = ColorMatrixColorFilter(colorMatrix)
        paint.colorFilter = colorMatrixFilter
        canvas.drawBitmap(bmp, 0F, 0F, paint)
        binding.ivModifiedFrontImage.setImageBitmap(bmpGrayscale)
        return bmpGrayscale
    }
    private fun toGrayScaleBack(original: Bitmap): Bitmap {
        val bmp = original.copy(Bitmap.Config.ARGB_8888, true)
        val bmpGrayscale = Bitmap.createBitmap(bmp.width, bmp.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmpGrayscale)
        val paint = Paint()
        val colorMatrix = ColorMatrix()
        colorMatrix.setSaturation(0f)
        val colorMatrixFilter = ColorMatrixColorFilter(colorMatrix)
        paint.colorFilter = colorMatrixFilter
        canvas.drawBitmap(bmp, 0F, 0F, paint)
        binding.ivModifiedBackImage.setImageBitmap(bmpGrayscale)
        return bmpGrayscale
    }
    //toWhiteScale:
    //Copy From Advanced Account Creator if needed.
    //Image Processing to recognise more accurate text - End.

    //Text Recognising - Start:
    //Call processTextRecognitionResultFront to....
    //....Recognize Front NID Whole Text & Check (NID or Not & Old or Smart)
    private fun runTextRecognitionCheckFront(bitmap: Bitmap) {
        val frontImage = InputImage.fromBitmap(bitmap, 0)
        recognizer
            .process(frontImage)
            .addOnSuccessListener { text ->
                processTextRecognitionResultFront(text)
            }.addOnFailureListener { e ->
                e.printStackTrace()
                showToast(e.localizedMessage ?: getString(R.string.error_default_msg))
            }
    }
    //Recognize Front NID Whole Text & Check (NID or Not & Old or Smart)
    @SuppressLint("SetTextI18n")
    private fun processTextRecognitionResultFront(result: Text) {
        var finalText = ""
        val resultText = result.text
        for (block in result.textBlocks) {
            for (line in block.lines) {
                finalText += line.text + " \n"
                nidFrontText += line.text + " "
            }
            finalText += "\n"
        }
        Log.d(TAG, "processTextRecognitionResultFront: $finalText & $resultText")
        Log.d(TAG, "processTextRecognitionResult nidTextFront: $nidFrontText")

        binding.tvFrontImageText.text = finalText.ifEmpty {
            getString(R.string.no_text_found)
        }

        Linkify.addLinks(binding.tvFrontImageText, Linkify.ALL)

        //ImageTest (NID or Not & Old or Smart)
        //NID or Not
        if(finalText.contains("Name:")
            or finalText.contains("Name")
            or finalText.contains("Narne")
            or finalText.contains("Narme")
            or finalText.contains("Narhe")
            && finalText.contains("Date of Birth")
            or finalText.contains("Date of Bith")
            or finalText.contains("Date of Brth")
            or finalText.contains("Date of B")) {
            binding.apply {
                stepOneNidFront.visibility = View.GONE
                stepTwoNidBack.visibility = View.VISIBLE
                stepThreeGetInfo.visibility = View.GONE
                stepFourInfoEntry.visibility = View.GONE
                tvFrontImageError.visibility = View.GONE
            }
        } else if (finalText.contains("<<<<<")
            or finalText.contains("Blood")
            or finalText.contains("ঠিকানা")) {
            selectedNidBoth = 0
            binding.tvFrontImageError.visibility = View.VISIBLE
            binding.tvFrontImageError.text = "This is not the front side of your NID!!"
        } else {
            selectedNidBoth = 0
            binding.tvFrontImageError.visibility = View.VISIBLE
            binding.tvFrontImageError.text = "NID Front Image Can Not Recognise Required Data!"
            //Toast.makeText(applicationContext, "NID Front Image Can Not Recognise Required Data!", Toast.LENGTH_SHORT).show()
        }
        //Old or Smart
        selectedNidFront = if (finalText.contains("Name:") && finalText.contains("নাম:")){
            OLD
        } else if (finalText.contains("Name")
            or finalText.contains("Narme")
            or finalText.contains("Narhe")
            && finalText.contains("NID")
            or finalText.contains("Date of B")
            or finalText.contains("NiD")){
            NEW
        } else {
            0
        }
        Log.d(TAG, "processTextRecognitionResult Front: $selectedNidFront")

        checkNID()
    }

    //Call processTextRecognitionResultBack to....
    //....Recognize Back NID Whole Text & Check (NID or Not & Old or Smart)
    private fun runTextRecognitionCheckBack(bitmap: Bitmap) {
        val backImage = InputImage.fromBitmap(bitmap, 0)
        Log.d(TAG, "1runTextRecognition inputImage: $backImage, bitmap: $bitmap")

        recognizer
            .process(backImage)
            .addOnSuccessListener { text ->
                processTextRecognitionResultBack(text)
            }.addOnFailureListener { e ->
                e.printStackTrace()
                showToast(e.localizedMessage ?: getString(R.string.error_default_msg))
            }
    }
    //Recognize Back NID Whole Text & Check (NID or Not & Old or Smart)
    @SuppressLint("SetTextI18n")
    private fun processTextRecognitionResultBack(result: Text) {
        //Recognised Text
        var finalText = ""
        val resultText = result.text
        for (block in result.textBlocks) {
            for (line in block.lines) {
                finalText += line.text + " \n"
                nidBackText += line.text + " "
            }
            finalText += "\n"
        }

        Log.d(TAG, "processTextRecognitionResult nidTextBack: $nidBackText")

        Log.d(TAG, finalText)
        Log.d(TAG, resultText)

        binding.tvBackImageText.text = finalText.ifEmpty {
            getString(R.string.no_text_found)
        }

        Linkify.addLinks(binding.tvBackImageText, Linkify.ALL)

        //ImageTest (NID or Not & Old or Smart)
        //NID or Not
        if(finalText.contains("ঠিকানা") or finalText.contains("Blood")) {
            binding.apply {
                tvBackImageError.visibility = View.GONE
                stepOneNidFront.visibility = View.GONE
                stepTwoNidBack.visibility = View.GONE
                stepThreeGetInfo.visibility = View.VISIBLE
                stepFourInfoEntry.visibility = View.GONE
            }
        } else if (finalText.contains("Name")
            or finalText.contains("National ID Card")
            or finalText.contains("People's Republic of Bangladesh")) {
            selectedNidBoth = 0
            binding.tvBackImageError.visibility = View.VISIBLE
            binding.tvBackImageError.text = "This is not the back side of your NID!!"
        } else {
            selectedNidBoth = 0
            binding.tvBackImageError.visibility = View.VISIBLE
            binding.tvBackImageError.text = "NID Back Image Can Not Recognise Required Data!"
        }
        //Old or Smart
        selectedNidBack = if (finalText.contains("Place of Birth")
            or finalText.contains("Date")
            or finalText.contains("<<<")){
            NEW
        } else {
            OLD
        }
        Log.d(TAG, "processTextRecognitionResult Back: $selectedNidBack")
        checkNID()
    }

    @SuppressLint("SetTextI18n")
    private fun checkNID() {
        selectedNidBoth = if (selectedNidFront == NEW && selectedNidBack == NEW) {
            NEW
        } else if (selectedNidFront == NEW && selectedNidBack == OLD) {
            0
        } else if (selectedNidFront == OLD && selectedNidBack == NEW) {
            0
        } else if (selectedNidFront == OLD && selectedNidBack == OLD) {
            OLD
        } else {
            0
        }

        when (selectedNidBoth) {
            OLD -> {
                showToast(getString(R.string.recognized_data_from_old))
            }
            NEW -> {
                showToast(getString(R.string.recognized_data_from_smart))
            }
            /*else -> {
                showToast(getString(R.string.nid_type_not_matching))
            }*/
        }
        Log.d(TAG, "checkNID: front $selectedNidFront, back $selectedNidBack & both $selectedNidBoth")
    }

    //Detect Info:
    //Call processDetectInformationFront to Detect Front NID Info
    private fun runTextRecognitionDetectInfoFront(bitmap: Bitmap) {
        val frontImage = InputImage.fromBitmap(bitmap, 0)
        recognizer
            .process(frontImage)
            .addOnSuccessListener { text ->
                processDetectInformationFront(text)
            }.addOnFailureListener { e ->
                e.printStackTrace()
                showToast(e.localizedMessage ?: getString(R.string.error_default_msg))
            }
    }
    //Detect Front NID Info (Name & Birthday)
    private fun processDetectInformationFront(result: Text) {
        var checkedText = ""
        var userName = ""
        var dateOfBirth = ""

        //NameEng - Using continue & break.
        if (selectedNidBoth == 1) { //Printed or Old
            for (block in result.textBlocks) {
                val blockText = block.text
                if (blockText.contains("Name:")){
                    userName += blockText.drop(6)
                }
                Log.d(TAG, "detectInfo userName 1: $userName [$blockText]")
            }
        } else if (selectedNidBoth == 2) { //NewSmart NID
            for (block in result.textBlocks) {
                val blockText = block.text
                if (blockText.contains("Name")
                    or blockText.contains("Narne")
                    or blockText.contains("Narme")
                    or blockText.contains("Narhe")){
                    checkedText = blockText
                    continue
                }
                userName = checkedText
                Log.d(TAG, "detectInfo userName 2: $checkedText [$blockText]")
                if (checkedText == "Name") {
                    userName = blockText
                    break
                } else if (checkedText == "Narne") {
                    userName = blockText
                    break
                } else if (checkedText == "Narme") {
                    userName = blockText
                    break
                } else if (checkedText == "Narhe") {
                    userName = blockText
                    break
                }
                Log.d(TAG, "detectInfo userName 3: checkedText: $checkedText, userName: $userName & blockText: $blockText")
            }
        }
        if (userName.contains("Name")) {
            userName = userName.drop(5)
        }

        //DoB - Same for both (selectedNidBoth = 1 or 2)
        for (block in result.textBlocks) {
            for (line in block.lines) {
                val lineText = line.text
                if (lineText.contains("Date of Birth")) {
                    dateOfBirth = lineText.drop(14)
                } else if (lineText.contains("Date of Bith")){
                    dateOfBirth = lineText.drop(13)
                } else if (lineText.contains("Date of Brth")){
                    dateOfBirth = lineText.drop(13)
                }
                Log.d(TAG, "detectInfo DoB: $dateOfBirth [$lineText]")
            }
        }

        //NID No:
        if (selectedNidBoth == 1) { //Printed or Old
            for (block in result.textBlocks) {
                val blockText = block.text
                if (blockText.contains("ID NO:")){
                    nidNo += blockText.drop(7)
                } else if (blockText.contains("NID No")){ //Same Line
                    nidNo += blockText.drop(7)
                }
            }
        } else if (selectedNidBoth == 2) { //NewSmart NID
            Log.d(TAG, "processDetectInformationFront: Calling === YESSS")
            for (block in result.textBlocks) {
                for (line in block.lines) {
                    val lineText = line.text
                    if (lineText.contains("Jan")) {
                        break
                    } else if (lineText.contains("Feb")) {
                        break
                    } else if (lineText.contains("Mar")) {
                        break
                    } else if (lineText.contains("Apr")) {
                        break
                    } else if (lineText.contains("May")) {
                        break
                    } else if (lineText.contains("Jun")) {
                        break
                    } else if (lineText.contains("Jul")) {
                        break
                    } else if (lineText.contains("Aug")) {
                        break
                    } else if (lineText.contains("Sep")) {
                        break
                    } else if (lineText.contains("Oct")) {
                        break
                    } else if (lineText.contains("Nov")) {
                        break
                    } else if (lineText.contains("Dec")
                        or lineText.contains("DEC")
                        or lineText.contains("Des")) {
                        break
                    }
                    Log.d(TAG, "detectInfo NID No B: $lineText")
                }
            }
        }

        binding.apply {
            (etUserName as TextView).text = userName
            tvDateOfBirth.text = dateOfBirth
        }
    }

    //Call processDetectInformationBack to Detect Back NID Info.
    private fun runTextRecognitionDetectInfoBack(bitmap: Bitmap) {
        val backImage = InputImage.fromBitmap(bitmap, 0)
        Log.d(TAG, "1runTextRecognition inputImage: $backImage, bitmap: $bitmap")

        recognizer
            .process(backImage)
            .addOnSuccessListener { text ->
                Log.d(TAG, "2runTextRecognition Successful & TextSend: [$text]")
                processDetectInformationBack(text)
            }.addOnFailureListener { e ->
                e.printStackTrace()
                showToast(e.localizedMessage ?: getString(R.string.error_default_msg))
            }
    }
    //Detect Back NID Info:
    @SuppressLint("SetTextI18n")
    private fun processDetectInformationBack(result: Text) {
        var bGroup = ""
        //Blood Group
        for (block in result.textBlocks) {
            for (line in block.lines) {
                for (element in line.elements) {
                    val elementText = element.text
                    if (elementText.contains("A+")) {
                        bGroup = "A+"
                    } else if (elementText.contains("A-")) {
                        bGroup = "A-"
                    } else if (elementText.contains("AB+")) {
                        bGroup = "AB+"
                    } else if (elementText.contains("AB-")) {
                        bGroup = "AB-"
                    } else if (elementText.contains("B+")) {
                        bGroup = "B+"
                    } else if (elementText.contains("B")) {
                        bGroup = "B+"
                    } else if (elementText.contains("B-")) {
                        bGroup = "B-"
                    } else if (elementText.contains("O+")) {
                        bGroup = "O+"
                    } else if (elementText.contains("O-")) {
                        bGroup = "O-"
                    } else if (elementText.contains("0+")) {
                        bGroup = "O+"
                    } else if (elementText.contains("0-")) {
                        bGroup = "O-"
                    }
                }
            }
        }

        binding.apply {
            (etBloodGroup as TextView).text = bGroup
        }
    }
    //Text Recognising - End.

    //Extra
    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun isTextValid(text: String?): Boolean {
        if (text == null) {
            return false
        }
        return text.isNotEmpty() and (text != getString(R.string.no_text_found))
    }

    companion object {
        private const val OLD = 1
        private const val NEW = 2
    }


    private fun validationAutoFill() {
        PrefUtils.init(requireContext()).saveStringData(PrefUtils.PREF_PARENT_BP, (binding.etBpNo as TextView).text.toString())

        var bpCheck = 0
        binding.apply {
            //Error for BP NO:
            //val bpNo: String = etPhnNo.text.toString()
            val bpNo = if(etBpNo.text == null)  "" else etBpNo.text.toString()
            if(bpNo.isNotEmpty()){
                layoutBpNo.apply {
                    error = null
                    bpCheck = 1
                }
            } else{
                layoutBpNo.apply {
                    error = "Please Enter Your BP No"
                }
            }

            Log.d(TAG, "validationAutoFill: ")
            if (bpCheck == 1) {
                stepOneNidFront.visibility = View.GONE
                stepTwoNidBack.visibility = View.GONE
                stepThreeGetInfo.visibility = View.GONE
                stepFourInfoEntry.visibility = View.VISIBLE
            } /*else {
                Snackbar.make(binding.root, "Please Enter...", Snackbar.LENGTH_LONG).setBackgroundTint(Color.BLUE).show()
            }*/


        }



    }

    private fun validationDataEntry() {
        var phnCheck = 0
        var passCheck: Int
        var conPassCheck = 0
        binding.apply {
            //Error for phn:
            //val phnNo: String = etPhnNo.text.toString()
            val phnNo = if(etPhnNo.text == null)  "" else etPhnNo.text.toString()
            if(TextUtils.isEmpty(phnNo)){
                layoutPhnNo.apply {
                    error = "Please Enter Your Mobile No."
                }
            }else if(!ExtraUtils.isMobIsBDNo(phnNo)){
                layoutPhnNo.apply {
                    error = "Mobile number is not valid!"
                }
            }  else{
                layoutPhnNo.apply {
                    error = null
                    phnCheck = 1
                }
            }

            //Error for mail:
            val mail = if(etEmail.text == null)  "" else etEmail.text.toString()
            if(TextUtils.isEmpty(mail)){
                layoutEmail.apply {
                    error = "Please Enter Your Mail Address."
                }
            }else if(!ExtraUtils.isValidMail(mail)){
                layoutEmail.apply {
                    error = "Mail address is not valid!"
                }
            }  else{
                layoutEmail.apply {
                    error = null
                    phnCheck = 1
                }
            }

            //Error for Password & Confirm Password:
            val pass = if(etSetPassword.text == null)  "" else etSetPassword.text.toString()
            val conPass = if(etConfirmPassword.text == null)  "" else etConfirmPassword.text.toString()
            //Password
            if(TextUtils.isEmpty(pass)){
                layoutPass.apply {
                    error = "Please Set Password."
                }
            } else if (pass.contains(" ")) {
                layoutPass.apply {
                    error = "Please Can't Contain Space!"
                }
            } else if (pass.contains("!") or pass.contains("@") or pass.contains("#")
                or pass.contains("$")  or pass.contains("%") or pass.contains("^")
                or pass.contains("&")  or pass.contains("*") or pass.contains("(")
                or pass.contains(")")  or pass.contains("-") or pass.contains("_")
                or pass.contains("=")  or pass.contains("+") or pass.contains("/")
            ) {
                layoutPass.apply {
                    error = "Please Can't Contain Symbol!"
                }
            } else {
                layoutPass.apply {
                    error = null
                    passCheck = 1
                    //Confirm Password
                    if(TextUtils.isEmpty(conPass) || conPass != pass){
                        layoutConPass.apply {
                            error = "Password Do Not Match!"
                        }
                    }else{
                        layoutConPass.apply {
                            error = null
                            conPassCheck = 1
                        }
                    }

                    if (phnCheck == 1 && passCheck == 1 && conPassCheck == 1) {
                        //OTP
                        /*val dialog = DialogFragmentOTP()
                        dialog.show(parentFragmentManager, "")*/
                        //Direct Register
                        binding.progress.progress.visibility = View.VISIBLE
                        userRegistration()
                    }
                }
            }


        }

    }

    private fun userRegistration() {
        //After All validation checking
        val user = UserRegister()
        user.empCode = (binding.etBpNo as TextView).text.toString()
        user.empName = (binding.etUserName as TextView).text.toString()
        user.bDay = binding.tvDateOfBirth.text.toString()
        user.bGroup = (binding.etBloodGroup as TextView).text.toString()
        user.empMobile = (binding.etPhnNo as TextView).text.toString()
        user.empMail = (binding.etEmail as TextView).text.toString()
        user.password = (binding.etSetPassword as TextView).text.toString()

        Log.d(TAG, "sendRegisterRequest User: $user")

        sendRegistrationRequest(user)
    }

    private fun sendRegistrationRequest(user : UserRegister){

        //UserInteraction.setFlag(requireActivity())
        regViewModel.userRegistration(user).observe(viewLifecycleOwner){
            val statusCode = it?.returnCode ?: ""
            val message = it?.returnText ?: "No response"
            if (statusCode == "200") {
                Log.d(TAG,"sendRegistrationRequest: Registered Successfully (msg: $message)")
                Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()//Snackbar
                dismiss()
            } else {
                Log.d(TAG,"sendRegistrationRequest: Registration Failed (msg: $message)")
                Snackbar.make(binding.root, message, BaseTransientBottomBar.LENGTH_SHORT).show()
            }
            binding.progress.progress.visibility = View.GONE
            //UserInteraction.clearFlag(requireActivity())
        }
    }

}