package ati.limited.cph.network

class ApiResponse<T> {
    var message: String? = null
    var statusCode: Int? = null
    var status: Int? = null
    var objResponse: T? = null
        private set
    var listResponse: MutableList<T>? = null

    constructor()

    constructor(message: String?) {
        this.message = message
    }

    constructor(statusCode: Int?) {
        this.statusCode = statusCode
    }

    fun setObjResponse(objResponse: T) {
        this.objResponse = objResponse
    }
}

/*class ApiResponse<T> {
    var message: String? = null
    var statusCode: Int? = null
    var objResponse: T? = null
    var listResponse: MutableList<T>? = null
}*/