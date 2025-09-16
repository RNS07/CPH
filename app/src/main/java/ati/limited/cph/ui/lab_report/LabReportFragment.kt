package ati.limited.cph.ui.lab_report

import android.Manifest.permission.READ_EXTERNAL_STORAGE
import android.Manifest.permission.WRITE_EXTERNAL_STORAGE
import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.checkSelfPermission
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import ati.limited.cph.R
import ati.limited.cph.databinding.FragmentLabReportBinding
import ati.limited.cph.model.*
import ati.limited.cph.utils.PrefUtils
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import java.io.File
import java.io.FileWriter
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class LabReportFragment : Fragment(),
    ConsultationAdapter.ReportTypeListener,
    LabReportAdapterPatientSelect.LabReportPatientSelectListener,
    LabReportAdapterSelfReport.LabReportSelfListener {

    private lateinit var binding: FragmentLabReportBinding

    private lateinit var labReportViewModel: LabReportViewModel

    private var dependents: MutableList<Dependents> = mutableListOf()

    private var dummyLabReport: MutableList<DummyLabReport> = mutableListOf()

    private var testResult: MutableList<TestResult> = mutableListOf()

    private var registrationNo: String? = null

    private var patientName : String ?= null

    private var pageHeight = 1120
    private var pageWidth = 792

    private var PERMCODE = 101

    @SuppressLint("SetTextI18n")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        labReportViewModel = ViewModelProvider(this)[LabReportViewModel::class.java]

        binding = FragmentLabReportBinding.inflate(inflater, container, false)
        val root: View = binding.root

        dummyLabReport()

        dummyTestResult()

        setRadioListener()

        getConsultations()

        binding.apply {
            val name = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_NAME)
            tvPatientName.text = "Patient: $name"
        }

        //Add Dependents into List
        val context = context
        if(context != null){
            val dependentTxt = PrefUtils.init(context).getStringData(PrefUtils.PREF_DEPENDENT_INFO)
            if(!TextUtils.isEmpty(dependentTxt)){
                val turnsType = object : TypeToken<List<Dependents>>() {}.type
                val dependentList = Gson().fromJson<List<Dependents>>(dependentTxt, turnsType)
                if(!dependentList.isNullOrEmpty()){
                    dependents.addAll(dependentList)
                }
            }
        }

        if (checkPermissions()) {
            //Toast.makeText(requireContext(), "Permissions Granted.", Toast.LENGTH_LONG).show()
            Log.d("TAG", "onCreateView: checkPermissions -> Permissions Granted!")
        } else {
            requestPermission()
        }

        getLabReports()

        setRecyclerViewDependents(dependents)

        return root
    }

    //Dummy Data - Lab Report
    private fun dummyLabReport() {
        dummyLabReport.add(DummyLabReport("A Test", "abc", "13012", "20 Sep, 2022",0,"R220600067332","ARMAN AL MASUD", 0,
            "https://www.africau.edu/images/default/sample.pdf"))
        dummyLabReport.add(DummyLabReport("B Test", "mno", "11082", "17 Sep, 2022", 0,"R220600067332", "ARMAN AL MASUD",1,
            "https://www.africau.edu/images/default/sample.pdf"))
        dummyLabReport.add(DummyLabReport("C Test", "pqr", "10001", "25 Aug, 2022", 1,"R220600067333","ARMAN AL MASUD", 1,
            "https://www.africau.edu/images/default/sample.pdf"))
        dummyLabReport.add(DummyLabReport("D Test", "xyz", "10001", "11 Aug, 2022",1 ,"R220600067336","ARMAN AL MASUD", 1,
            "https://www.africau.edu/images/default/sample.pdf"))
    }

    //Dummy Data - Test Result
    private fun dummyTestResult() {
        testResult.add(TestResult("HbA1c", "5.9", "%", "< 6.5 %"))

        testResult.add(TestResult("Blood glucose Fasting ", "5.25", "mmol/L", "4.2 - 6.4"))

        testResult.add(TestResult("Lipid profile", "", "", ""))
        testResult.add(TestResult("S.Cholesterol (Total) ", "194", "mg/dl", "150 - 200 mg/dl"))
        testResult.add(TestResult("Triglyceride ", "5.153", "mg/dl", "50 - 150 mg/dl"))
        testResult.add(TestResult("HDL - Cholesterol", "44", "mg/dl", "35 - 65 mg/dl"))
        testResult.add(TestResult("LDL - Cholesterol ", "135", "mg/dl", "<150 mg/dl"))

        testResult.add(TestResult("LFT (GOT, GPT, ALP, Bili)", "", "", ""))
        testResult.add(TestResult("Bilirubin (Total)", "0.35", "mg/dl", "0.2 - 1.2 mg/dl"))
        testResult.add(TestResult("S.ALT (SGPT)", "16", "U/L", "Up to 63 U/L"))
        testResult.add(TestResult("S.AST (SGOT)", "23", "U/L", "Up to 40 U/L"))
        testResult.add(TestResult("Alk phosphatase ", "101.0", "IU/L", "46 - 116 IUL"))

        testResult.add(TestResult("S. Uric Acid", "7.79", "mg/dl", "M: 3.4 - 7.1, F: 2.4 - 6.6 mg/dl"))

        testResult.add(TestResult("S. Creatinine ", "0.70", "mg/dL", "0.4 - 1.3 mg/dL"))

        testResult.add(TestResult("S. Urea  ", "20.33", "mg/dl", "15 - 45 mg/dl"))
    }

    //Radio Listener
    private fun setRadioListener() {

        binding.layoutPatientSelf.visibility = View.VISIBLE
        binding.layoutPatientSelect.visibility = View.GONE

        binding.rbAppointmentSelf.isChecked = true

        binding.rgPatientType.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rb_appointment_self -> {
                    binding.layoutPatientSelf.visibility = View.VISIBLE
                    binding.layoutPatientSelect.visibility = View.GONE
                }
                R.id.rb_appointment_dependents -> {
                    binding.layoutPatientSelect.visibility = View.VISIBLE
                    binding.layoutPatientSelf.visibility = View.GONE
                }
            }
            requireActivity().invalidateOptionsMenu()
        }
    }

    //Permissions CheckUp - Start:
    private fun checkPermissions(): Boolean {
        val writeStoragePermission = checkSelfPermission(requireContext(), WRITE_EXTERNAL_STORAGE)
        val readStoragePermission = checkSelfPermission(requireContext(), READ_EXTERNAL_STORAGE)
        return writeStoragePermission == PackageManager.PERMISSION_GRANTED && readStoragePermission == PackageManager.PERMISSION_GRANTED
    }

    private fun requestPermission() {
        ActivityCompat.requestPermissions(requireActivity(), arrayOf(READ_EXTERNAL_STORAGE, WRITE_EXTERNAL_STORAGE), PERMCODE)
    }
    //Permissions CheckUp - End.

    //Radio Group : Self
    //Self Lab Reports : Call From API
    private fun getLabReports(){
        /*val param = AppointmentParam()
        param.PPATIENTNO = registrationNo*/
        setRecyclerViewLabReports(dummyLabReport)
        /*appointmentStatusViewModel.getUpcomingAppointmentList(param).observe(viewLifecycleOwner) {

            if (it != null) {
                val listResponse = it.P_RETRNMSG1
                val message = it.P_RETRNMSG0
                message?.let { it1 ->
                    //Snackbar.make(binding.root, it1, Snackbar.LENGTH_SHORT).show()
                    Log.d("TAG", "getUpcomingAppointments msg: $it1")
                }
                listResponse?.let { it2 ->
                    setRecyclerViewUpcoming(it2)//, "S")
                    //setRadioListenerUpcoming(it2)
                }
            } else {
                Snackbar.make(binding.root, "No Data Found", Snackbar.LENGTH_SHORT).show()
            }
        }*/
    }

    private fun getConsultations(){
        val param = AppointmentParam()
        param.PPATIENTNO = "R14010000009575"

        labReportViewModel.getConsultationList(param).observe(viewLifecycleOwner) {

            if (it != null) {
                val listResponse = it.P_RETRNMSG1
                val message = it.P_RETRNMSG0
                message?.let { it1 ->
                    //Snackbar.make(binding.root, it1, Snackbar.LENGTH_SHORT).show()
                    Log.d("TAG", "getAppointmentHistory msg: $it1")
                }
                listResponse?.let { it2 ->
                    setRecyclerViewConsultations(it2)
                }
            } else {
                Snackbar.make(binding.root, "No Data Found", Snackbar.LENGTH_SHORT).show()
            }
        }

    }

    //Self Consultations Recycler View
    private fun setRecyclerViewConsultations(appointments: MutableList<AppointmentHistory>) {//, filterID: String) {
        if(appointments.isEmpty()){
            binding.layoutListEmpty.visibility = View.VISIBLE
        } else{
            val activity = activity
            if(activity != null){
                binding.layoutListEmpty.visibility = View.GONE
                val adapter = ConsultationAdapter(appointments, activity, this)//, filterID)
                binding.rvConsultations.layoutManager = LinearLayoutManager(requireActivity())
                binding.rvConsultations.isNestedScrollingEnabled = false
                binding.rvConsultations.adapter = adapter
            }
        }
    }

    override fun onSelectConsultation(appointmentHistory: AppointmentHistory, pos: Int) {
        val dialog = PatientReportsDialogFragment()
        dialog.init(appointmentHistory)
        dialog.show(parentFragmentManager, "")
    }

    //Self Lab Reports Recycler View
    private fun setRecyclerViewLabReports(reports: MutableList<DummyLabReport>) {
        val activity = activity
        if(activity != null){
            val adapter = LabReportAdapterSelfReport(reports, this)
            binding.rvReport.layoutManager = LinearLayoutManager(requireActivity())
            binding.rvReport.isNestedScrollingEnabled = false
            binding.rvReport.adapter = adapter
        }
    }

    //Generate Lab Report
    override fun onGenerateLabReport(report: DummyLabReport, pos: Int) {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle(R.string.download_pdf)
        builder.setMessage(R.string.download_lab_report_pdf_msg)
        builder.setPositiveButton(R.string.yes) { _, _ ->
            checkSDKVersion(report)
            //downloadLabReport(report)
        }
        builder.setNegativeButton(R.string.no) { dialog, _ ->
            dialog.dismiss()
        }
        val dialog = builder.create()
        dialog.show()
    }

    //Generate PDF from Real-Time Data*** - Start :
    //Check SDK Version
    @SuppressLint("ObsoleteSdkInt")
    private fun checkSDKVersion(report: DummyLabReport) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            //verifyStoragePermissions(requireActivity())

            generateLabReportPDF(report)

        }
    }

    //Generate PDF
    @SuppressLint("SimpleDateFormat")
    private fun generateLabReportPDF(dummyLabReport: DummyLabReport) {
        //BarCode - Reg - Start:
        var bitMatrix: BitMatrix? = null
        bitMatrix = MultiFormatWriter().encode(dummyLabReport.patientId, BarcodeFormat.CODE_128, 160, 42)
        val width = bitMatrix.width
        val height = bitMatrix.height
        val pixels = IntArray(width * height)
        for (i in 0 until height) {
            for (j in 0 until width) {
                if (bitMatrix[j, i]) {
                    pixels[i * width + j] = -0x1000000
                } else {
                    pixels[i * width + j] = -0x1
                }
            }
        }
        val bitmapRegBarCode = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmapRegBarCode.setPixels(pixels, 0, width, 0, 0, width, height)
        //BarCode - Reg - End.

        //BarCode - VN - Start:
        var bitMatrixVn: BitMatrix? = null
        val hintsVn = ""
        bitMatrixVn = MultiFormatWriter().encode("L012206269558", BarcodeFormat.CODE_128, 160, 42)
        val widthVn = bitMatrixVn.width
        val heightVn = bitMatrixVn.height
        val pixelsVn = IntArray(widthVn * heightVn)
        for (i in 0 until heightVn) {
            for (j in 0 until widthVn) {
                if (bitMatrixVn[j, i]) {
                    pixelsVn[i * widthVn + j] = -0x1000000
                } else {
                    pixelsVn[i * widthVn + j] = -0x1
                }
            }
        }
        val bitmapVnBarCode = Bitmap.createBitmap(widthVn, heightVn, Bitmap.Config.ARGB_8888)
        bitmapVnBarCode.setPixels(pixelsVn, 0, widthVn, 0, 0, widthVn, heightVn)
        //BarCode - Reg - End.

        //Crete PDF
        val pdfDocument = PdfDocument()
        val paint = Paint()
        val title = Paint()
        val text = Paint()

        val myPageInfo: PdfDocument.PageInfo? = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val myPage: PdfDocument.Page = pdfDocument.startPage(myPageInfo)
        val canvas: Canvas = myPage.canvas

        //Photo
        //bmp = BitmapFactory.decodeResource(resources, R.mipmap.img_medical_team)
        canvas.drawBitmap(bitmapRegBarCode, 40F, 143.5F, paint)
        canvas.drawBitmap(bitmapVnBarCode, 600F, 143.5F, paint)



        text.typeface = Typeface.defaultFromStyle(Typeface.NORMAL)
        text.color = ContextCompat.getColor(requireContext(), R.color.black)
        title.textSize = 20F
        //title.textAlign = Paint.Align.CENTER
        canvas.drawText("Central Police Hospital, Dhaka", 265F, 80F, title)

        val line = Paint()
        line.strokeWidth = 2f



        //Department Name
        //Horizontal lines
        canvas.drawLine(50F, 100F, 750F, 100F, line)
        canvas.drawLine(50F, 130F, 750F, 130F, line)
        //Vertical lines
        canvas.drawLine(50F, 100F, 50F, 130F, line)
        canvas.drawLine(750F, 100F, 750F, 130F, line)

        text.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)

        text.color = ContextCompat.getColor(requireContext(), R.color.black)
        //title.textAlign = Paint.Align.CENTER
        text.textSize = 20F
        //title.textAlign = Paint.Align.CENTER
        canvas.drawText("Dept. of Lab Medicine(Pathology)", 250F, 122.5F, title)

        //Department Name
        //Horizontal lines
        canvas.drawLine(50F, 140F, 750F, 140F, line)
        canvas.drawLine(50F, 190F, 750F, 190F, line)
        canvas.drawLine(50F, 300F, 750F, 300F, line)
        canvas.drawLine(50F, 360F, 750F, 360F, line)
        canvas.drawLine(50F, 390F, 750F, 390F, line)
        canvas.drawLine(50F, 420F, 750F, 420F, line)
        canvas.drawLine(50F, 450F, 750F, 450F, line)
        //Vertical lines
        canvas.drawLine(50F, 140F, 50F, 450F, line)
        canvas.drawLine(750F, 140F, 750F, 450F, line)



        text.textSize = 18F
        canvas.drawText("VN :L012206269558", 220F, 170F, text)
        canvas.drawText("HN :R220600067332", 410F, 170F, text)

        //Box-3
        text.textSize = 18F
        canvas.drawText("VN    : L012206269558", 60F, 210F, text)
        canvas.drawText("CPHID : R220600067332", 60F, 235F, text)
        canvas.drawText("Name : ${dummyLabReport.patientName}", 60F, 260F, text)
        canvas.drawText("Ref. By : ${dummyLabReport.referredID}", 60F, 285F, text)
        canvas.drawText("Age :  ", 450F, 235F, text)
        canvas.drawText("Gender :", 450F, 260F, text)

        //Box-4
        text.textSize = 16F
        canvas.drawText("Specimen : Blood", 60F, 320F, text)
        canvas.drawText("Voucher Date : 06/06/2022 16:52:44", 220F, 320F, text)
        canvas.drawText("Finalized Date :", 500F, 320F, text)
        canvas.drawText("Investigation HbA1c, Glucose ( FBS ), Lipid profile, LFT (GOT, GPT, ALP, Bili)), S.Uric Acid.", 60F, 345F, text)

        text.textSize = 20F
        canvas.drawText("BIOCHEMISTRY PROFILE", 270F, 382F, title)

        text.textSize = 15F

        canvas.drawText("Estimations are carried out by () Series of Analyzer", 200F, 410F, text)

        //Report Title-Box
        text.textSize = 15F
        title.textSize = 17F

        canvas.drawText("Parameter", 60F, 440F, title)
        canvas.drawText("Result", 275F, 440F, title)
        canvas.drawText("Unit", 432F, 440F, title)
        canvas.drawText("Reference Range", 570F, 440F, title)

        /*canvas.drawText(report[0].parameter, 60F, 470F, text)
        canvas.drawText(report[0].result, 250F, 470F, text)
        canvas.drawText(report[0].unit, 420F, 470F, text)
        canvas.drawText(report[0].referenceRange, 570F, 470F, text)*/

        /*canvas.drawText("HbA1c", 60F, 470F, text)
        canvas.drawText("5.9", 250F, 470F, text)
        canvas.drawText("%", 420F, 470F, text)
        canvas.drawText("< 6.5 %", 570F, 470F, text)

        canvas.drawText("Blood glucose Fasting ", 60F, 490F, text)
        canvas.drawText("5.25", 250F, 490F, text)
        canvas.drawText("mmol/L", 420F, 490F, text)
        canvas.drawText("4.2 - 6.4", 570F, 490F, text)

        canvas.drawText("Lipid profile  ", 60F, 510F, title)

        canvas.drawText("S.Cholesterol (Total) ", 70F, 530F, text)
        canvas.drawText("194", 250F, 530F, text)
        canvas.drawText("mg/dl", 420F, 530F, text)
        canvas.drawText("150 - 200 mg/dl", 570F, 530F, text)

        canvas.drawText("Triglyceride ", 70F, 550F, text)
        canvas.drawText("153", 250F, 550F, text)
        canvas.drawText("mg/dl", 420F, 550F, text)
        canvas.drawText("50 - 150 mg/dl", 570F, 550F, text)

        canvas.drawText("HDL - Cholesterol  ", 70F, 570F, text)
        canvas.drawText("44", 250F, 570F, text)
        canvas.drawText("mg/dl", 420F, 570F, text)
        canvas.drawText("35 - 65 mg/dl", 570F, 570F, text)

        canvas.drawText("LDL - Cholesterol  ", 70F, 590F, text)
        canvas.drawText("135", 250F, 590F, text)
        canvas.drawText("mg/dl", 420F, 590F, text)
        canvas.drawText("<150 mg/dl", 570F, 590F, text)

        canvas.drawText("LFT (GOT, GPT, ALP, Bili)", 60F, 610F, title)

        canvas.drawText("Bilirubin (Total) ", 70F, 630F, text)
        canvas.drawText("0.35", 250F, 630F, text)
        canvas.drawText("mg/dl", 420F, 630F, text)
        canvas.drawText("0.2 - 1.2 mg/dl", 570F, 630F, text)

        canvas.drawText("S.ALT (SGPT)", 70F, 650F, text)
        canvas.drawText("16", 250F, 650F, text)
        canvas.drawText("U/L", 420F, 650F, text)
        canvas.drawText("Up to 63 U/L", 570F, 650F, text)

        canvas.drawText("S.AST ( SGOT)", 70F, 670F, text)
        canvas.drawText("23", 250F, 670F, text)
        canvas.drawText("U/L", 420F, 670F, text)
        canvas.drawText("Up to 40 U/L", 570F, 670F, text)

        canvas.drawText("Alk phosphatase ", 70F, 690F, text)
        canvas.drawText("101.0", 250F, 690F, text)
        canvas.drawText("IU/L", 420F, 690F, text)
        canvas.drawText("46 - 116 IUL", 570F, 690F, text)

        canvas.drawText("S. Uric Acid ", 60F, 710F, text)
        canvas.drawText("7.79", 250F, 710F, text)
        canvas.drawText("mg/dl", 420F, 710F, text)
        canvas.drawText("M: 3.4 - 7.1, F: 2.4 - 6.6 mg/dl", 570F, 710F, text)

        canvas.drawText("S. Creatinine ", 60F, 730F, text)
        canvas.drawText("0.70", 250F, 730F, text)
        canvas.drawText("mg / dL", 420F, 730F, text)
        canvas.drawText("0.4 - 1.3 mg / dL", 570F, 730F, text)

        canvas.drawText("S. Urea ", 60F, 750F, text)
        canvas.drawText("20.33", 250F, 750F, text)
        canvas.drawText("mg/dl", 420F, 750F, text)
        canvas.drawText("15 - 45 mg/dl", 570F, 750F, text)*/

        //Test Result:
        var yAx = 470F
        for(r in testResult){
            canvas.drawText(r.parameter, 60F, yAx, text)
            canvas.drawText(r.result, 275F, yAx, text)
            canvas.drawText(r.unit, 432F, yAx, text)
            canvas.drawText(r.referenceRange, 570F, yAx, text)
            yAx += 20F
        }

        text.textSize = 10F
        title.textSize = 12F

        val simpleDate = SimpleDateFormat("dd/MM/yyyy hh:mm:ss")
        val currentDate = simpleDate.format(Date())

        canvas.drawText("Printed By: $patientName", 20F, 1090F, title)
        canvas.drawText("Print Time: $currentDate (MobileApps)", 300F, 1090F, text)
        canvas.drawText("www.cph.police.gov.bd", 640F, 1090F, text)

        canvas.drawText("Central Police Hospital, Rajarbagh, Dhaka.", 20F, 1111F, text)
        canvas.drawText("Tel: 029358757;01796500117   Fax: 029342297", 280F, 1111F, title)
        canvas.drawText("Developed By: www.ati.limited.net", 590F, 1111F, text)

        pdfDocument.finishPage(myPage)

        /*val current = LocalDateTime.now()

        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS")
        val dateWithTime = current.format(formatter)*/



        val simpleDateFileName = SimpleDateFormat("yyyyMdd_hhmmss")
        val currentDateFileName = simpleDateFileName.format(Date())

        val fileName = "${currentDateFileName}_${dummyLabReport.testName}_${dummyLabReport.patientName}"

        val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)

        //val file = File(Environment.getDownloadCacheDirectory(), fileName)
        //val dir = Environment.getExternalStorageState()

        val file = File(dir, "$fileName.pdf")

//        try {
//            /*if(file.exists()){
//                pdfDocument.writeTo(FileOutputStream(file))
//                Toast.makeText(requireContext(), "PDF file generated successfully.", Toast.LENGTH_SHORT).show()
//            }else{
//                Toast.makeText(requireContext(), "File Not found", Toast.LENGTH_SHORT).show()
//            }*/
//
//            pdfDocument.writeTo(FileOutputStream(file))
//            Toast.makeText(requireContext(), "PDF file generated successfully.", Toast.LENGTH_SHORT).show()
//
//            //pdfOpen(file)
//            //openPdf(file.toString(), Environment.DIRECTORY_DOWNLOADS)
//        } catch (e: Exception) {
//            e.printStackTrace()
//            Toast.makeText(requireContext(), "Failed!", Toast.LENGTH_SHORT).show()
//        }
//        pdfDocument.close()



        //Attempt-123002
        /*var str1 = ""
        val folder1 = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).toString())
        if (folder1.exists()) {
            str1 = folder1.toString() + File.separator
        }*/

        var str1 = ""
        val folder1 = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS).toString()
        )
        if (folder1.exists()) {
            str1 = folder1.toString().toString() + File.separator
        }

        createFile("Report PDF", "$fileName.pdf", str1)
    }

    private fun createFile(sBody: String?, FileName: String?, Where: String?) {
        Log.d("TAG", "createFile: Calling === YESSS")
        try {
            val gpxFile = File(Where, FileName)
            val writer = FileWriter(gpxFile)
            writer.append(sBody)
            writer.flush()
            writer.close()
            Log.d("TAG", "createFile: (Success) : $sBody, $FileName & $Where.")
            Toast.makeText(requireContext(), "PDF generated successfully.", Toast.LENGTH_SHORT).show()
        } catch (e: IOException) {
            Log.d("TAG", "createFile: (Failed) : $sBody, $FileName & $Where.")
            Toast.makeText(requireContext(), "Failed to create pdf file!", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }

    // Method for opening a pdf file-Try#1
    private fun pdfOpen(file: File) {
        //Setting the intent for pdf reader
        val path = Uri.fromFile(file)
        val pdfIntent = Intent(Intent.ACTION_VIEW)
        pdfIntent.setDataAndType(path, "application/pdf")
        pdfIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        try {
            requireActivity().startActivity(pdfIntent)
            Log.d("TAG", "openPdf: Calling pdfOpen === YESSS")
            Toast.makeText(requireActivity(), "File opening...", Toast.LENGTH_SHORT).show()
        } catch (e: ActivityNotFoundException) {
            Log.d("TAG", "openPdf: Calling pdfOpen === NOOO")
            Toast.makeText(requireActivity(), "Can't open pdf file", Toast.LENGTH_SHORT).show()
        }
    }

    // Method for opening a pdf file-Try#2
    private fun openPdf(file: String, directory: String) {
        Log.d("TAG", "openPdf Function Calling === YESSS")
        val pdfFile = File(
            Environment.getExternalStorageDirectory().toString() + "/" + directory + "/" + file
        )
        val path = Uri.fromFile(pdfFile)

        // Setting the intent for pdf reader
        val pdfIntent = Intent(Intent.ACTION_VIEW)
        pdfIntent.setDataAndType(path, "application/pdf")
        pdfIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        try {
            startActivity(pdfIntent)
            Log.d("TAG", "openPdf: Calling === YESSS")
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(requireActivity(), "Can't read pdf file", Toast.LENGTH_SHORT).show()
        }
    }



    //Radio Group : Dependents
    private fun setRecyclerViewDependents(dependents: MutableList<Dependents>) {
        val activity = activity
        if(activity != null){
            val adapter = LabReportAdapterPatientSelect(dependents,  activity,this)
            binding.rvDependentsList.layoutManager = LinearLayoutManager(requireActivity())
            binding.rvDependentsList.isNestedScrollingEnabled = false
            binding.rvDependentsList.adapter = adapter
        }
    }

    @SuppressLint("SetTextI18n")
    override fun onSelectDependent(dependents: Dependents, pos: Int) {
        if (dependents.regNo != null) {
            binding.apply {
                val dialog = LabReportDependentDialogFragment()
                dialog.init(dependents)
                dialog.show(parentFragmentManager, "")
                //layoutLabReports.visibility = View.VISIBLE
                //layoutPatientSelect.visibility = View.GONE
                /*patientName = dependents.dpntName
                registrationNo = dependents.regNo
                Log.d("TAG", "onSelectDependent: patientName $patientName & registrationNo $registrationNo")
                getLabReports()
                tvPatientName.text = "Patient: $patientName"*/
            }
        } else {
            notRegisteredDependent()
        }
    }

    private fun notRegisteredDependent() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle(R.string.reg_error)
        builder.setMessage(R.string.reg_error_msg)
        builder.setNegativeButton(R.string.close) { dialog, _ ->
            dialog.dismiss()
        }
        val dialog = builder.create()
        dialog.show()
    }



}