package com.nedal.vrcinema

import android.graphics.SurfaceTexture
import android.opengl.GLES11Ext
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.view.Surface
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.concurrent.atomic.AtomicReference
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class VRRenderer(private val settings: VRSettings) : GLSurfaceView.Renderer {
    private val vertexData = floatArrayOf(-1f,-1f,0f,1f, 1f,-1f,1f,1f, -1f,1f,0f,0f, 1f,1f,1f,0f)
    private val vertices: FloatBuffer = ByteBuffer.allocateDirect(vertexData.size*4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply { put(vertexData).position(0) }
    private var program=0; private var textureId=0; private var surfaceTexture: SurfaceTexture?=null; private var surface: Surface?=null
    private var position=0L; private var mode=0; private var subtitle=""; private val pendingSubtitle=AtomicReference("")
    fun videoSurface(): Surface? = surface
    fun setMode(value: Int) { mode=value }
    fun setSubtitle(value: String) { pendingSubtitle.set(value) }
    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) { GLES20.glClearColor(0f,0f,0f,1f); program=ShaderUtils.link(ShaderUtils.VERTEX,ShaderUtils.FRAGMENT); textureId=IntArray(1).also { GLES20.glGenTextures(1,it,0) }[0]; GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,textureId); GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,GLES20.GL_TEXTURE_MIN_FILTER,GLES20.GL_LINEAR); surfaceTexture=SurfaceTexture(textureId); surface=Surface(surfaceTexture); surfaceTexture?.setOnFrameAvailableListener { } }
    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) { GLES20.glViewport(0,0,width,height) }
    override fun onDrawFrame(gl: GL10?) { GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT); surfaceTexture?.updateTexImage(); subtitle=pendingSubtitle.get(); GLES20.glUseProgram(program); vertices.position(0); val pos=GLES20.glGetAttribLocation(program,"aPosition"); val uv=GLES20.glGetAttribLocation(program,"aTexCoord"); vertices.position(0); GLES20.glVertexAttribPointer(pos,2,GLES20.GL_FLOAT,false,16,vertices); GLES20.glEnableVertexAttribArray(pos); vertices.position(2); GLES20.glVertexAttribPointer(uv,2,GLES20.GL_FLOAT,false,16,vertices); GLES20.glEnableVertexAttribArray(uv); GLES20.glUniform1f(GLES20.glGetUniformLocation(program,"k1"),settings.distortionK1); GLES20.glUniform1f(GLES20.glGetUniformLocation(program,"k2"),settings.distortionK2); GLES20.glUniform1f(GLES20.glGetUniformLocation(program,"scale"),settings.screenScale); GLES20.glUniform1f(GLES20.glGetUniformLocation(program,"shift"),settings.horizontalShift); GLES20.glUniform1i(GLES20.glGetUniformLocation(program,"layoutMode"),mode); GLES20.glActiveTexture(GLES20.GL_TEXTURE0); GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,textureId); GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP,0,4) }
    fun release() { surface?.release(); surfaceTexture?.release(); surface=null; surfaceTexture=null }
}
