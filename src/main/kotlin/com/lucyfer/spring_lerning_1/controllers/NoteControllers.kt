package com.lucyfer.spring_lerning_1.controllers

import com.lucyfer.spring_lerning_1.controllers.NoteControllers.NoteResponse
import com.lucyfer.spring_lerning_1.database.model.Note
import com.lucyfer.spring_lerning_1.database.repository.NoteRepository
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.bson.types.ObjectId
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.Instant
import java.util.logging.Logger

@RestController
@RequestMapping("/notes")
class NoteControllers(val noteRepository: NoteRepository) {

    data class NoteRequest(
        val id: String?,
        @field:NotBlank(message = "title can't be blank")
        val title: String,
        val content: String,
        val color: Long,
    )

    data class NoteResponse(
        val id: String?,
        val title: String,
        val content: String,
        val color: Long,
        val createdAt: Instant
    )

    @PostMapping
    fun save(@Valid @RequestBody body: NoteRequest): NoteResponse{
        val ownerId = SecurityContextHolder.getContext().authentication.principal as String
        val note = noteRepository.save(Note(
            id = body.id?.let { ObjectId(it) } ?: ObjectId.get(),
            title = body.title,
            content = body.content,
            color = body.color,
            createdAt = Instant.now(),
            ownerId = ObjectId(ownerId),
        ))
        return noteResponseMapper(note)
    }

    @GetMapping
    fun findByOwnerId(
    ): List<NoteResponse>{
        val ownerId = SecurityContextHolder.getContext().authentication.principal as String
        return noteRepository.findByOwnerId(ObjectId(ownerId)).map { note -> noteResponseMapper(note) }
    }


//    @GetMapping
//    fun findByOwnerId(
//        @RequestParam(required = true) ownerId: String
//    ): List<NoteResponse>{
//        return repository.findByOwnerId(ObjectId(ownerId)).map { note -> noteResponseMapper(note) }
//    }


    @DeleteMapping(path = ["/{id}"])
    fun deleteNoteById(@PathVariable id: String){
        val note = noteRepository.findById(ObjectId(id)).orElseThrow {
            IllegalArgumentException("Note not fond")
        }
        val ownerId = SecurityContextHolder.getContext().authentication.principal as String
        if(note.ownerId.toHexString()==ownerId){
            noteRepository.deleteById(ObjectId(id))

        }
    }


}

fun noteResponseMapper(note: Note): NoteResponse{
    return note.let {
        NoteResponse(
            id = it.id.toHexString(),
            title = it.title,
            content = it.content,
            color = it.color,
            createdAt =it.createdAt
        )
    }
}