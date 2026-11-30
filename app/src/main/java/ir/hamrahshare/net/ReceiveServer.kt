package ir.hamrahshare.net

import fi.iki.elonen.NanoHTTPD
import java.io.File

class ReceiveServer(private val folder: File, port: Int = 8765) : NanoHTTPD(port) {

    var onFileReceived: ((String) -> Unit)? = null

    override fun serve(session: IHTTPSession): Response {
        if (session.method == Method.GET && session.uri == "/") {
            return newFixedLengthResponse("Befrest ready")
        }
        if (session.method == Method.POST && session.uri == "/upload") {
            val tempFiles = HashMap<String, String>()
            return try {
                session.parseBody(tempFiles)
                val name = session.parameters["name"]?.firstOrNull()
                    ?.substringAfterLast('/')?.substringAfterLast('\\')
                    ?.takeIf { it.isNotBlank() }
                    ?: "file_${System.currentTimeMillis()}"
                val temp = tempFiles["postData"]?.let(::File)
                    ?: return newFixedLengthResponse(Response.Status.BAD_REQUEST, "text/plain", "No file")
                temp.copyTo(File(folder, name), overwrite = true)
                onFileReceived?.invoke(name)
                newFixedLengthResponse("OK")
            } catch (e: Exception) {
                newFixedLengthResponse(Response.Status.INTERNAL_ERROR, "text/plain", e.message ?: "error")
            }
        }
        return newFixedLengthResponse(Response.Status.NOT_FOUND, "text/plain", "Not found")
    }
}
