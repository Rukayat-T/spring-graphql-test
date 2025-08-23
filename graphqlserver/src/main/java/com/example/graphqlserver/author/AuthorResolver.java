package com.example.graphqlserver.author;

import com.example.graphqlserver.book.Book;
import com.netflix.dgs.codegen.generated.types.AuthorDetails;
import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import lombok.RequiredArgsConstructor;

import java.util.List;

@DgsComponent
@RequiredArgsConstructor
public class AuthorResolver {

    private final AuthorRepository authorRepository;

    @DgsQuery
    public List<Author> authors(){
        return authorRepository.findAll();
    }

    @DgsQuery
    public Author getAuthor(@InputArgument Integer id){
        return authorRepository.findById(id).orElse(null);
    }

    @DgsMutation
    public Author addAuthor(@InputArgument AuthorDetails authorDetails){
        return authorRepository.save(
                Author.builder()
                        .name(authorDetails.getName())
                        .build());
    }
}
