package ati.limited.cph.ui.dashboard

import android.annotation.SuppressLint
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import ati.limited.cph.R
import ati.limited.cph.databinding.FragmentDashboardBinding
import ati.limited.cph.model.*
import ati.limited.cph.utils.PrefUtils
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class DashboardFragment : Fragment() {

    private lateinit var binding: FragmentDashboardBinding

    private lateinit var dashboardViewModel: DashboardViewModel

    private var dependents: MutableList<Dependents> = mutableListOf()

    private var dummyAppointment: MutableList<DummyAppointment> = mutableListOf()

    private var upComingAppointment: MutableList<AppointmentUpComing> = mutableListOf()

    private var report: MutableList<DummyLabReport> = mutableListOf()

    @SuppressLint("SetTextI18n")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        dashboardViewModel = ViewModelProvider(this)[DashboardViewModel::class.java]

        binding = FragmentDashboardBinding.inflate(inflater, container, false)
        val root: View = binding.root

        val userName = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_NAME)

        binding.apply {
            tvWelcomeBp.text = "${getString(R.string.welcome)}, $userName!"

            btnCreateAppointment.setOnClickListener {
                val dialog = AppointmentFollowUpDialogFragment()
                dialog.show(parentFragmentManager, "")
            }
        }

        //Add All Dependents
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

        val userID = PrefUtils.init(requireContext()).getIntData(PrefUtils.PREF_USER_ID)

        dummyData()

        dummyLabData()

        setRecyclerViewNext(upComingAppointment)

        getAppointmentUpcoming()

        setRecyclerNewReport(report, userID)

        return root
    }

    private fun dummyLabData() {
        report.add(DummyLabReport("A Test", "abc", "13012", "20 Sep, 2022",0,"7332",
            "Saleh Mohammed Tanvir", 0, "https://www.africau.edu/images/default/sample.pdf"))
        report.add(DummyLabReport("B Test", "xyz", "11082", "17 Sep, 2022", 0,"123000",
            "Saleh Mohammed Tanvir",1, "https://www.africau.edu/images/default/sample.pdf"))
        report.add(DummyLabReport("C Test", "mno", "10001", "25 Aug, 2022", 1,"123001",
            "Mrs. Rehana Begum", 1, "https://www.africau.edu/images/default/sample.pdf"))
        report.add(DummyLabReport("D Test", "O+", "10001", "11 Aug, 2022",1 ,"123003",
            "Ramisa Binte Saleh", 1, "https://www.africau.edu/images/default/sample.pdf"))
    }

    private fun dummyData() {
        dummyAppointment.add(DummyAppointment("12 Jan, 2023", "Cardiology","",0,123000, "ARMAN AL MASUD","", "",  "", "","","Evening", 0, "",0, "-"))
        dummyAppointment.add(DummyAppointment("20 Jan, 2023",  "Gynecology","",1,123000, "Mrs. Ramisa Binte Masud","", "",  "", "","","Morning", 0, "", 0,"-"))
        dummyAppointment.add(DummyAppointment("14 Feb, 2023",  "Cardiology","",1,123000, "Mst. Khadija Begum","", "",  "", "","","Evening", 0, "", 0,"-"))

        dummyAppointment.add(DummyAppointment("12 Nov, 2022", "Cardiology","",0,123000, "ARMAN AL MASUD","", "",  "", "","","Evening", 1,  "",1,"01 Jan, 2023"))
        dummyAppointment.add(DummyAppointment("14 Oct, 2022",  "Gynecology","",1,123000, "Mrs. Ramisa Binte Masud","", "",  "", "","","Morning", 1,  "", 1,"17 Jan, 2023"))
        dummyAppointment.add(DummyAppointment("14 Oct, 2022",  "Gynecology","",1,123000, "Rafsan Bin Masud","", "",  "", "","","Evening", 1, "", 0,"-"))
        dummyAppointment.add(DummyAppointment("10 Oct, 2022",  "Cardiology","",1,123000, "Mst. Khadija Begum","", "",  "", "","","Evening", 1,  "",1 ,"11 Feb, 2023"))
        dummyAppointment.add(DummyAppointment("7 Aug, 2022", "Gynecology","",1,123000, "Mrs. Rehana Begum","", "",  "", "","","Evening", 1,  "",1, "4 Feb, 2023"))
    }

    private fun getAppointmentUpcoming(){
        /*var regNo: String? = ""
        for (d in dependents) {
            regNo = d.regNo
        }
        Log.d("TAG", "getAppointmentUpcoming: $regNo")*/

        //val reg = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_REG_NO)

        val param = AppointmentParam()

        param.PPATIENTNO = "R2110000146044"//regNo//reg

        dashboardViewModel.getUpcomingAppointmentList(param).observe(viewLifecycleOwner) {
            if (it != null) {
                val listResponse = it.P_RETRNMSG1
                val message = it.P_RETRNMSG0
                message?.let { it1 ->
                    //Snackbar.make(binding.root, it1, Snackbar.LENGTH_SHORT).show()
                    Log.d("TAG", "getUpcomingAppointments msg: $it1")
                }
                listResponse?.let { it2 ->
                    setRecyclerViewNext(it2)
                }
            } else {
                Snackbar.make(binding.root, "No Data Found", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun setRecyclerViewNext(dummyAppointments: MutableList<AppointmentUpComing>) {
        val activity = activity
        if(activity != null){
            val adapter = DashboardUpComingAppointmentAdapter(dummyAppointments, activity)//,this, filterID)
            binding.rvAppointmentNext.layoutManager = LinearLayoutManager(requireActivity())
            binding.rvAppointmentNext.isNestedScrollingEnabled = false
            binding.rvAppointmentNext.adapter = adapter
        }
    }

    private fun setRecyclerNewReport(dummyLabReport: MutableList<DummyLabReport>, filterID: Int) {
        val activity = activity
        if(activity != null){
            val adapter = DashboardNewReportAdapter(dummyLabReport, activity,this, filterID)
            binding.rvNewLabReports.layoutManager = LinearLayoutManager(requireActivity() ,LinearLayoutManager.HORIZONTAL ,false)
            binding.rvNewLabReports.isNestedScrollingEnabled = false
            binding.rvNewLabReports.adapter = adapter
        }
    }

}