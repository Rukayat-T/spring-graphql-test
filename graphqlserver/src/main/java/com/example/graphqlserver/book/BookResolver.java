package com.example.graphqlserver.book;

import com.example.graphqlserver.author.Author;
import com.example.graphqlserver.author.AuthorRepository;
import com.example.graphqlserver.author.AuthorResolver;
import com.netflix.dgs.codegen.generated.types.BookDetails;
import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.DgsData;
import com.netflix.graphql.dgs.InputArgument;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.util.List;

@DgsComponent
@RequiredArgsConstructor
public class BookResolver {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final AuthorResolver authorResolver;

    @DgsQuery
    public List<Book> books(){
        return bookRepository.findAll();
    }

    @DgsQuery
    public Book getBook(@InputArgument Integer id){
        return bookRepository.findById(id).orElse(null);
    }

//    @DgsData(parentType = "Book")
    // we need to map the author to the schema hence the schema mapping rather than query mapping
    // this was initially named "getAuthor", but I was getting null because graphql wasn't mapping the field author correctly, and that was because
    // of the name of the method. in a schema mapping, you are trying to show graphql what the relationship is for querying a nested object?
    // that's why it's not called "author".
    // I realised that I was thinking in a rest kind of way.
    // i have also implemented dgs, so it has changed to @dgsdata
//    public Author author(Book book){
//        return Author.getAuthor(book.authorId());
//    }

    @DgsMutation
    public Book addBook(@InputArgument BookDetails bookDetails){
        return bookRepository.save(
                Book.builder()
                        .name(bookDetails.getName())
                        .author(authorResolver.getAuthor(bookDetails.getAuthorId()))
                        .pageCount(bookDetails.getPageCount())
                        .build());
    }

}
