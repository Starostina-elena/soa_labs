package lab.people.api;

import lab.people.model.OrganizationData;
import lab.people.model.PersonData;
import lab.people.model.PersonList;
import lab.people.service.PeopleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(produces = MediaType.APPLICATION_XML_VALUE)
public class PeopleController {
    private final PeopleService service;

    public PeopleController(PeopleService service) {
        this.service = service;
    }

    @GetMapping("/persons")
    public PersonList all() {
        return new PersonList(service.all());
    }

    @GetMapping("/persons/{id}")
    public PersonData get(@PathVariable String id) {
        return service.get(Validation.id(id));
    }

    @PostMapping(value = "/persons", consumes = MediaType.APPLICATION_XML_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public PersonData create(@RequestBody(required = false) PersonData body) {
        var validation = new Validation();
        var input = validation.personInput(body);
        validation.finish();
        return service.create(input);
    }

    @PatchMapping(value = "/persons/{id}", consumes = MediaType.APPLICATION_XML_VALUE)
    public PersonData update(@PathVariable String id, @RequestBody(required = false) PersonData body) {
        var validation = new Validation();
        Long personId = validation.positiveId(id, "id");
        var input = validation.personInput(body);
        validation.finish();
        return service.update(personId, input);
    }

    @DeleteMapping("/persons/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        service.delete(Validation.id(id));
    }

    @PostMapping("/fire/all/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void fire(@PathVariable String id) {
        service.fire(Validation.id(id));
    }

    @PostMapping(value = "/merge/{id1}/{id2}/new-name/new-address", consumes = MediaType.APPLICATION_XML_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public OrganizationData merge(@PathVariable String id1, @PathVariable String id2, @RequestBody(required = false) OrganizationData body) {
        var validation = new Validation();
        Long firstId = validation.positiveId(id1, "id1");
        Long secondId = validation.positiveId(id2, "id2");
        var input = validation.mergeInput(firstId, secondId, body);
        validation.finish();
        return new OrganizationData(service.merge(firstId, secondId, input));
    }
}
