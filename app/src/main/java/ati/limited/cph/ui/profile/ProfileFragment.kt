package ati.limited.cph.ui.profile

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import ati.limited.cph.R
import ati.limited.cph.databinding.FragmentProfileBinding
import ati.limited.cph.model.Address
import ati.limited.cph.utils.PrefUtils
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.dil.sr.utils.DateTimeUtils
import com.github.drjacky.imagepicker.ImagePicker
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

class ProfileFragment : Fragment() {

    private lateinit var binding: FragmentProfileBinding

    private var address: MutableList<Address> = mutableListOf()

    @SuppressLint("SetTextI18n")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val profileViewModel = ViewModelProvider(this)[ProfileViewModel::class.java]

        binding = FragmentProfileBinding.inflate(inflater, container, false)
        val root: View = binding.root

        val bpNo   = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_BP_NO)
        val name   = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_NAME)
        val dob    = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_DOB)
        val doj    = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_DOJ)
        val bGroup = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_B_GROUP)
        val age    = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_AGE)
        val nidNo  = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_NID)
        val gender = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_GENDER)
        val phone  = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_MOBILE)
        val rank   = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_RANK)
        val unit   = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_UNIT)
        val fName  = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_FATHER)
        val mName  = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_MOTHER)

        Log.d("TAG", "Checking Shared Pref Data - Output:: name: bpNo: $bpNo, name: $name, dob: $dob, doj: $doj, bGroup: $bGroup, age: $age, nidNo: $nidNo, rank $rank, fName: $fName, mName: $mName")

        val photo = R.mipmap.policeman

        binding.apply {
            tvBpNo.text            = "${getString(R.string.bp_no_)} $bpNo"
            tvUserNameProfile.text = name
            tvDateOfBirth.text     = dob
            tvBloodGroup.text      = bGroup
            tvAge.text             = age
            //tvNidNo.text         = nidNo
            tvGender.text          = gender
            tvJoiningDate.text     = doj
            tvDateOfJoining.text   = doj
            tvMobileNo.text        = phone
            tvUserRole.text        = "$rank, $unit"
            tvRank.text            = rank
            tvUnit.text            = unit
            tvFatherName.text      = fName
            tvMotherName.text      = mName

            ivProfilePhoto.let {
                Glide.with(requireContext())
                    .load(photo)
                    .apply(RequestOptions.circleCropTransform())
                    .error(R.drawable.ic_menu_camera)
                    .into(it)
            }

            btnEditProfile.setOnClickListener {
                infoDisplay.visibility = View.GONE
                infoEdit.visibility = View.VISIBLE
            }

            (etUserName      as TextView).text = name
            (etDateOfBirth   as TextView).text = dob
            (etDateOfJoining as TextView).text = doj
            (etBloodGroup    as TextView).text = bGroup
            (etGender        as TextView).text = gender
            (etPhnNo         as TextView).text = phone
            (etFatherName    as TextView).text = fName
            (etMotherName    as TextView).text = mName

            btnChangeProfilePhoto.setOnClickListener(){
                openCameraIntent()
            }

            etDateOfBirth.setOnClickListener{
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
                                "dd-MM-yyyy"
                            )
                            (etDateOfBirth as TextView).text = selectedDt
                        }
                    })
            }

            etDateOfJoining.setOnClickListener{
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
                                "dd-MM-yyyy"
                            )
                            (etDateOfJoining as TextView).text = selectedDt
                        }
                    })
            }

            etBloodGroup.apply {
                val banks = resources.getStringArray(R.array.blood_group_array)
                val arrayAdapter = ArrayAdapter(context, android.R.layout.select_dialog_item, banks)
                setAdapter(arrayAdapter)

                val value = etBloodGroup.adapter.toString()
                Log.d("TAG", "onItemSelected: $value ")
            }

            btnProfileUpdate.setOnClickListener {
                //
            }

            btnEditProfileCancel.setOnClickListener {
                infoEdit.visibility = View.GONE
                infoDisplay.visibility = View.VISIBLE
            }
        }

        val context = context
        if(context != null){
            val addressTxt = PrefUtils.init(context).getStringData(PrefUtils.PREF_ADDRESS_INFO)
            if(!TextUtils.isEmpty(addressTxt)){
                val turnsType = object : TypeToken<List<Address>>() {}.type
                val addressList = Gson().fromJson<List<Address>>(addressTxt, turnsType)
                if(!addressList.isNullOrEmpty()){
                    address.addAll(addressList)
                }
                setRecyclerView(address)
            }
        }
        return root
    }

    private fun openCameraIntent() {
        ImagePicker.with(requireActivity())
            .maxResultSize(512, 512, true)
            .createIntentFromDialog {
                cameraLauncher.launch(it)
            }
    }

    var file1 : File? = null
    private var cameraLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data
                if (data != null) {
                    val uri = data.data
                    if (uri != null) {
                        file1 = convertUriToFile(uri)
                        val bitmap = getUriToBitmap(uri)
                        if (bitmap != null) {
                            setImgDrawable(bitmap)
                        }
                    }
                }
            }
        }

    private fun convertUriToFile(uri : Uri) : File {
        val inputStream: InputStream? = requireActivity().contentResolver.openInputStream(uri)
        val file = File("${requireActivity().cacheDir}/abcd.jpg")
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
        //binding.ivNewProfilePhoto.setImageBitmap(bitmap)

        binding.ivNewProfilePhoto.setImageBitmap(bitmap)

        /*binding.ivNewProfilePhoto.let {
            Glide.with(requireContext())
                .load(bitmap)
                .apply(RequestOptions.circleCropTransform())
                .error(R.drawable.ic_menu_camera)
                .into(it)
        }*/
    }

    private fun setRecyclerView(address: MutableList<Address>) {
        val activity = activity
        if(activity != null){
            val adapter = AddressAdapter(address,  activity)
            binding.rvAddress.layoutManager = LinearLayoutManager(requireActivity())
            binding.rvAddress.isNestedScrollingEnabled = false
            binding.rvAddress.adapter = adapter
        }
    }

}