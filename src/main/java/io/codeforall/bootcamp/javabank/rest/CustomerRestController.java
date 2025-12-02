// java
package io.codeforall.bootcamp.javabank.rest;

import io.codeforall.bootcamp.javabank.rest.dto.CustomerDto;
import io.codeforall.bootcamp.javabank.rest.dto.AccountDto;
import io.codeforall.bootcamp.javabank.services.CustomerService; // ajuste se necessário
import javax.validation.Valid; // use jakarta.validation.Valid se o seu projeto for Boot 3+
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/customer")
public class CustomerRestController {

    private final CustomerService customerService;

    public CustomerRestController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @RequestMapping(method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CustomerDto>> list() {
        List<CustomerDto> all = customerService.findAll();
        return new ResponseEntity<>(all, HttpStatus.OK);
    }

    @RequestMapping(method = RequestMethod.GET, value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CustomerDto> getById(@PathVariable("id") Long id) {
        Optional<CustomerDto> dto = customerService.findById(id);
        return dto.map(d -> new ResponseEntity<>(d, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<CustomerDto>(HttpStatus.NOT_FOUND));
    }

    @RequestMapping(method = RequestMethod.GET, value = "/{cid}/account", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<AccountDto>> getAccounts(@PathVariable("cid") Long cid) {
        List<AccountDto> accounts = customerService.findAccountsByCustomer(cid);
        return new ResponseEntity<>(accounts, HttpStatus.OK);
    }

    @RequestMapping(method = RequestMethod.GET, value = "/{cid}/account/{aid}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AccountDto> getAccount(@PathVariable("cid") Long cid, @PathVariable("aid") Long aid) {
        Optional<AccountDto> dto = customerService.findAccountByCustomer(cid, aid);
        return dto.map(d -> new ResponseEntity<>(d, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<AccountDto>(HttpStatus.NOT_FOUND));
    }

    @RequestMapping(method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CustomerDto> create(@Valid @RequestBody CustomerDto payload, BindingResult br) {
        if (br.hasErrors()) {
            return new ResponseEntity<CustomerDto>(HttpStatus.BAD_REQUEST);
        }
        CustomerDto created = customerService.create(payload);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @RequestMapping(method = RequestMethod.PUT, value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CustomerDto> update(@PathVariable("id") Long id,
                                              @Valid @RequestBody CustomerDto payload,
                                              BindingResult br) {
        if (br.hasErrors()) {
            return new ResponseEntity<CustomerDto>(HttpStatus.BAD_REQUEST);
        }
        Optional<CustomerDto> updated = customerService.update(id, payload);
        return updated.map(d -> new ResponseEntity<>(d, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<CustomerDto>(HttpStatus.NOT_FOUND));
    }

    @RequestMapping(method = RequestMethod.DELETE, value = "/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable("id") Long id) {
        boolean ok = customerService.deleteCustomer(id);
        return ok ? new ResponseEntity<>(HttpStatus.NO_CONTENT) : new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @RequestMapping(method = RequestMethod.DELETE, value = "/{cid}/account/{aid}")
    public ResponseEntity<Void> deleteAccount(@PathVariable("cid") Long cid, @PathVariable("aid") Long aid) {
        boolean ok = customerService.deleteAccount(cid, aid);
        return ok ? new ResponseEntity<>(HttpStatus.NO_CONTENT) : new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
}
