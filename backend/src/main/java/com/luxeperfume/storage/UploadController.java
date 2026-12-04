package com.luxeperfume.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/uploads")
public class UploadController {
    private final Path root;
    public UploadController(@Value("${app.upload-dir:./uploads}") String directory) throws Exception {
        root=Path.of(directory).toAbsolutePath().normalize(); Files.createDirectories(root);
    }
    @PostMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public Map<String,String> upload(@RequestPart("file") MultipartFile file) throws Exception {
        if(file==null||file.isEmpty()||file.getSize()>1_572_864) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Image must be between 1 byte and 1.5 MB");
        String type=file.getContentType();
        String ext=switch(type==null?"":type){case "image/jpeg"->"jpg";case "image/png"->"png";case "image/webp"->"webp";default->throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,"Only JPG, PNG and WebP images are accepted");};
        byte[] header=new byte[12];int read;try(var stream=file.getInputStream()){read=stream.read(header);} 
        boolean signature=switch(ext){case "jpg"->read>=3&&(header[0]&255)==0xFF&&(header[1]&255)==0xD8&&(header[2]&255)==0xFF;case "png"->read>=8&&(header[0]&255)==0x89&&header[1]=='P'&&header[2]=='N'&&header[3]=='G';case "webp"->read>=12&&header[0]=='R'&&header[1]=='I'&&header[2]=='F'&&header[3]=='F'&&header[8]=='W'&&header[9]=='E'&&header[10]=='B'&&header[11]=='P';default->false;};
        if(!signature)throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,"Image content does not match its file type");
        String name=UUID.randomUUID()+"."+ext; Path destination=root.resolve(name).normalize();
        if(!destination.startsWith(root)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        file.transferTo(destination);
        return Map.of("url","/uploads/"+name);
    }
}
